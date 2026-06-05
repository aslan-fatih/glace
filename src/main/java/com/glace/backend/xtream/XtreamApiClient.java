package com.glace.backend.xtream;

import com.fasterxml.jackson.databind.JsonNode;
import com.glace.backend.exception.XtreamAuthException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class XtreamApiClient {

    private final WebClient webClient;

    public boolean authenticate(String host, String username, String password) {
        try {
            String url = buildApiUrl(host, username, password, "");
            JsonNode response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            if (response == null) return false;

            JsonNode userInfo = response.get("user_info");
            if (userInfo == null) return false;

            JsonNode authNode = userInfo.get("auth");
            return authNode != null && authNode.asInt() == 1;
        } catch (WebClientResponseException e) {
            log.warn("Xtream authentication HTTP error: {} {}", e.getStatusCode(), e.getMessage());
            return false;
        } catch (Exception e) {
            log.warn("Xtream authentication failed: {}", e.getMessage());
            return false;
        }
    }

    public JsonNode fetchLiveCategories(String host, String username, String password) {
        return fetch(host, username, password, "get_live_categories");
    }

    public JsonNode fetchLiveStreams(String host, String username, String password, String categoryId) {
        String action = categoryId != null && !categoryId.isBlank()
                ? "get_live_streams&category_id=" + categoryId
                : "get_live_streams";
        return fetch(host, username, password, action);
    }

    public JsonNode fetchVodCategories(String host, String username, String password) {
        return fetch(host, username, password, "get_vod_categories");
    }

    public JsonNode fetchVodStreams(String host, String username, String password, String categoryId) {
        String action = categoryId != null && !categoryId.isBlank()
                ? "get_vod_streams&category_id=" + categoryId
                : "get_vod_streams";
        return fetch(host, username, password, action);
    }

    public JsonNode fetchVodInfo(String host, String username, String password, String vodId) {
        return fetch(host, username, password, "get_vod_info&vod_id=" + vodId);
    }

    public JsonNode fetchSeriesCategories(String host, String username, String password) {
        return fetch(host, username, password, "get_series_categories");
    }

    public JsonNode fetchSeries(String host, String username, String password, String categoryId) {
        String action = categoryId != null && !categoryId.isBlank()
                ? "get_series&category_id=" + categoryId
                : "get_series";
        return fetch(host, username, password, action);
    }

    public JsonNode fetchSeriesInfo(String host, String username, String password, String seriesId) {
        return fetch(host, username, password, "get_series_info&series_id=" + seriesId);
    }

    public JsonNode fetchEpg(String host, String username, String password, String streamId, int limit) {
        return fetch(host, username, password, "get_short_epg&stream_id=" + streamId + "&limit=" + limit);
    }

    private JsonNode fetch(String host, String username, String password, String action) {
        try {
            String url = buildApiUrl(host, username, password, "&action=" + action);
            return webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(15))
                    .block();
        } catch (WebClientResponseException e) {
            log.error("Xtream API error for action '{}': {} {}", action, e.getStatusCode(), e.getMessage());
            throw new XtreamAuthException("Xtream API request failed: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error fetching Xtream data for action '{}': {}", action, e.getMessage());
            throw new XtreamAuthException("Failed to fetch data from Xtream: " + e.getMessage(), e);
        }
    }

    public String buildStreamUrl(String host, String username, String password, String type, String streamId, String extension) {
        String cleanHost = host.endsWith("/") ? host.substring(0, host.length() - 1) : host;
        return cleanHost + "/" + type + "/" + username + "/" + password + "/" + streamId
                + (extension != null && !extension.isBlank() ? "." + extension : "");
    }

    private String buildApiUrl(String host, String username, String password, String extraParams) {
        String cleanHost = host.endsWith("/") ? host.substring(0, host.length() - 1) : host;
        return cleanHost + "/player_api.php?username=" + username + "&password=" + password + extraParams;
    }
}
