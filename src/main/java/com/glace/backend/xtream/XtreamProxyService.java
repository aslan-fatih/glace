package com.glace.backend.xtream;

import com.fasterxml.jackson.databind.JsonNode;
import com.glace.backend.auth.JwtService;
import com.glace.backend.auth.XtreamCredentials;
import com.glace.backend.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class XtreamProxyService {

    private final XtreamApiClient xtreamApiClient;
    private final JwtService jwtService;

    private XtreamCredentials getCredentials(String token) {
        return jwtService.extractCredentials(token);
    }

    @Cacheable(value = "live-categories", key = "#token.substring(#token.length() - 20)")
    public List<CategoryDto> getLiveCategories(String token) {
        XtreamCredentials creds = getCredentials(token);
        JsonNode data = xtreamApiClient.fetchLiveCategories(creds.host(), creds.username(), creds.password());
        return parseCategories(data);
    }

    public List<ChannelDto> getLiveStreams(String token, String categoryId) {
        XtreamCredentials creds = getCredentials(token);
        JsonNode data = xtreamApiClient.fetchLiveStreams(creds.host(), creds.username(), creds.password(), categoryId);
        return parseChannels(data);
    }

    @Cacheable(value = "vod-categories", key = "#token.substring(#token.length() - 20)")
    public List<CategoryDto> getVodCategories(String token) {
        XtreamCredentials creds = getCredentials(token);
        JsonNode data = xtreamApiClient.fetchVodCategories(creds.host(), creds.username(), creds.password());
        return parseCategories(data);
    }

    public List<MovieDto> getVodStreams(String token, String categoryId) {
        XtreamCredentials creds = getCredentials(token);
        JsonNode data = xtreamApiClient.fetchVodStreams(creds.host(), creds.username(), creds.password(), categoryId);
        return parseMovies(data);
    }

    public MovieDto getVodInfo(String token, String vodId) {
        XtreamCredentials creds = getCredentials(token);
        JsonNode data = xtreamApiClient.fetchVodInfo(creds.host(), creds.username(), creds.password(), vodId);
        if (data == null) return null;
        JsonNode info = data.get("info");
        JsonNode movieData = data.get("movie_data");
        return parseMovieInfo(info, movieData);
    }

    @Cacheable(value = "series-categories", key = "#token.substring(#token.length() - 20)")
    public List<CategoryDto> getSeriesCategories(String token) {
        XtreamCredentials creds = getCredentials(token);
        JsonNode data = xtreamApiClient.fetchSeriesCategories(creds.host(), creds.username(), creds.password());
        return parseCategories(data);
    }

    public List<SeriesDto> getSeries(String token, String categoryId) {
        XtreamCredentials creds = getCredentials(token);
        JsonNode data = xtreamApiClient.fetchSeries(creds.host(), creds.username(), creds.password(), categoryId);
        return parseSeries(data);
    }

    public JsonNode getSeriesInfo(String token, String seriesId) {
        XtreamCredentials creds = getCredentials(token);
        return xtreamApiClient.fetchSeriesInfo(creds.host(), creds.username(), creds.password(), seriesId);
    }

    public List<EpgDto> getEpg(String token, String streamId, int limit) {
        XtreamCredentials creds = getCredentials(token);
        JsonNode data = xtreamApiClient.fetchEpg(creds.host(), creds.username(), creds.password(), streamId, limit);
        return parseEpg(data);
    }

    public SearchResultDto search(String token, String query) {
        if (query == null || query.isBlank()) {
            return SearchResultDto.builder().query(query).channels(List.of()).movies(List.of()).series(List.of()).totalResults(0).build();
        }
        String q = query.toLowerCase();

        List<ChannelDto> channels = getLiveStreams(token, null).stream()
                .filter(c -> c.getName() != null && c.getName().toLowerCase().contains(q))
                .limit(20).toList();

        List<MovieDto> movies = getVodStreams(token, null).stream()
                .filter(m -> m.getName() != null && m.getName().toLowerCase().contains(q))
                .limit(20).toList();

        List<SeriesDto> series = getSeries(token, null).stream()
                .filter(s -> s.getName() != null && s.getName().toLowerCase().contains(q))
                .limit(20).toList();

        int total = channels.size() + movies.size() + series.size();
        return SearchResultDto.builder()
                .query(query)
                .channels(channels)
                .movies(movies)
                .series(series)
                .totalResults(total)
                .build();
    }

    public String buildProxyStreamUrl(String token, String type, String streamId, String extension) {
        XtreamCredentials creds = getCredentials(token);
        return xtreamApiClient.buildStreamUrl(creds.host(), creds.username(), creds.password(), type, streamId, extension);
    }

    // --- Parsers ---

    private List<CategoryDto> parseCategories(JsonNode data) {
        List<CategoryDto> result = new ArrayList<>();
        if (data == null || !data.isArray()) return result;
        for (JsonNode node : data) {
            result.add(CategoryDto.builder()
                    .categoryId(getText(node, "category_id"))
                    .categoryName(getText(node, "category_name"))
                    .parentId(getInt(node, "parent_id"))
                    .build());
        }
        return result;
    }

    private List<ChannelDto> parseChannels(JsonNode data) {
        List<ChannelDto> result = new ArrayList<>();
        if (data == null || !data.isArray()) return result;
        for (JsonNode node : data) {
            result.add(ChannelDto.builder()
                    .streamId(getText(node, "stream_id"))
                    .name(getText(node, "name"))
                    .streamIcon(getText(node, "stream_icon"))
                    .categoryId(getText(node, "category_id"))
                    .epgChannelId(getText(node, "epg_channel_id"))
                    .num(getInt(node, "num"))
                    .build());
        }
        return result;
    }

    private List<MovieDto> parseMovies(JsonNode data) {
        List<MovieDto> result = new ArrayList<>();
        if (data == null || !data.isArray()) return result;
        for (JsonNode node : data) {
            result.add(MovieDto.builder()
                    .streamId(getText(node, "stream_id"))
                    .name(getText(node, "name"))
                    .streamIcon(getText(node, "stream_icon"))
                    .categoryId(getText(node, "category_id"))
                    .rating(getText(node, "rating"))
                    .releaseDate(getText(node, "added"))
                    .plot(getText(node, "plot"))
                    .cast(getText(node, "cast"))
                    .director(getText(node, "director"))
                    .genre(getText(node, "genre"))
                    .duration(getText(node, "duration"))
                    .containerExtension(getText(node, "container_extension"))
                    .build());
        }
        return result;
    }

    private MovieDto parseMovieInfo(JsonNode info, JsonNode movieData) {
        if (info == null) return null;
        return MovieDto.builder()
                .streamId(movieData != null ? getText(movieData, "stream_id") : "")
                .name(getText(info, "name"))
                .streamIcon(getText(info, "movie_image"))
                .rating(getText(info, "rating"))
                .releaseDate(getText(info, "releasedate"))
                .plot(getText(info, "plot"))
                .cast(getText(info, "cast"))
                .director(getText(info, "director"))
                .genre(getText(info, "genre"))
                .duration(getText(info, "duration"))
                .containerExtension(movieData != null ? getText(movieData, "container_extension") : "")
                .build();
    }

    private List<SeriesDto> parseSeries(JsonNode data) {
        List<SeriesDto> result = new ArrayList<>();
        if (data == null || !data.isArray()) return result;
        for (JsonNode node : data) {
            result.add(SeriesDto.builder()
                    .seriesId(getText(node, "series_id"))
                    .name(getText(node, "name"))
                    .cover(getText(node, "cover"))
                    .categoryId(getText(node, "category_id"))
                    .rating(getText(node, "rating"))
                    .plot(getText(node, "plot"))
                    .cast(getText(node, "cast"))
                    .director(getText(node, "director"))
                    .genre(getText(node, "genre"))
                    .releaseDate(getText(node, "releaseDate"))
                    .episodeRunTime(getInt(node, "episode_run_time"))
                    .build());
        }
        return result;
    }

    private List<EpgDto> parseEpg(JsonNode data) {
        List<EpgDto> result = new ArrayList<>();
        if (data == null) return result;
        JsonNode epgList = data.get("epg_listings");
        if (epgList == null || !epgList.isArray()) return result;
        for (JsonNode node : epgList) {
            result.add(EpgDto.builder()
                    .id(getText(node, "id"))
                    .epgId(getText(node, "epg_id"))
                    .title(decodeBase64(getText(node, "title")))
                    .lang(getText(node, "lang"))
                    .start(getText(node, "start"))
                    .end(getText(node, "end"))
                    .description(decodeBase64(getText(node, "description")))
                    .channelId(getText(node, "channel_id"))
                    .startTimestamp(getText(node, "start_timestamp"))
                    .stopTimestamp(getText(node, "stop_timestamp"))
                    .nowPlaying(getBool(node, "now_playing"))
                    .hasArchive(getBool(node, "has_archive"))
                    .build());
        }
        return result;
    }

    private String getText(JsonNode node, String field) {
        JsonNode n = node.get(field);
        return (n != null && !n.isNull()) ? n.asText() : "";
    }

    private int getInt(JsonNode node, String field) {
        JsonNode n = node.get(field);
        return (n != null && !n.isNull()) ? n.asInt() : 0;
    }

    private boolean getBool(JsonNode node, String field) {
        JsonNode n = node.get(field);
        return (n != null && !n.isNull()) && n.asBoolean();
    }

    private String decodeBase64(String encoded) {
        if (encoded == null || encoded.isBlank()) return encoded;
        try {
            return new String(java.util.Base64.getDecoder().decode(encoded));
        } catch (Exception e) {
            return encoded;
        }
    }
}
