package com.glace.backend.xtream;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.glace.backend.auth.JwtService;
import com.glace.backend.auth.XtreamCredentials;
import com.glace.backend.dto.CategoryDto;
import com.glace.backend.dto.ChannelDto;
import com.glace.backend.dto.MovieDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class XtreamProxyServiceTest {
    @Mock
    private XtreamApiClient xtreamApiClient;
    @Mock
    private JwtService jwtService;
    @InjectMocks
    private XtreamProxyService proxyService;
    private final ObjectMapper mapper = new ObjectMapper();
    private static final String TOKEN = "some.jwt.token";
    private static final XtreamCredentials CREDS =
            new XtreamCredentials("http://iptv.example.com", "user", "pass");
    @BeforeEach
    void setUp() {
        lenient().when(jwtService.extractCredentials(TOKEN)).thenReturn(CREDS);
    }
    @Test
    void getLiveCategories_shouldReturnParsedList() {
        ArrayNode array = mapper.createArrayNode();
        ObjectNode cat = mapper.createObjectNode();
        cat.put("category_id", "1");
        cat.put("category_name", "Sports");
        array.add(cat);
        when(xtreamApiClient.fetchLiveCategories(CREDS.host(), CREDS.username(), CREDS.password()))
                .thenReturn(array);
        List<CategoryDto> result = proxyService.getLiveCategories(TOKEN);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCategoryName()).isEqualTo("Sports");
    }
    @Test
    void getLiveStreams_shouldReturnParsedChannels() {
        ArrayNode array = mapper.createArrayNode();
        ObjectNode stream = mapper.createObjectNode();
        stream.put("stream_id", 42);
        stream.put("name", "CNN");
        stream.put("stream_icon", "http://icon.url/cnn.png");
        stream.put("category_id", "1");
        array.add(stream);
        when(xtreamApiClient.fetchLiveStreams(CREDS.host(), CREDS.username(), CREDS.password(), null))
                .thenReturn(array);
        List<ChannelDto> result = proxyService.getLiveStreams(TOKEN, null);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("CNN");
        assertThat(result.get(0).getStreamId()).isEqualTo("42");
    }
    @Test
    void getLiveStreams_nullData_shouldReturnEmptyList() {
        when(xtreamApiClient.fetchLiveStreams(CREDS.host(), CREDS.username(), CREDS.password(), null))
                .thenReturn(null);
        List<ChannelDto> result = proxyService.getLiveStreams(TOKEN, null);
        assertThat(result).isEmpty();
    }
    @Test
    void getVodStreams_shouldReturnParsedMovies() {
        ArrayNode array = mapper.createArrayNode();
        ObjectNode movie = mapper.createObjectNode();
        movie.put("stream_id", 10);
        movie.put("name", "Inception");
        movie.put("container_extension", "mkv");
        array.add(movie);
        when(xtreamApiClient.fetchVodStreams(CREDS.host(), CREDS.username(), CREDS.password(), null))
                .thenReturn(array);
        List<MovieDto> result = proxyService.getVodStreams(TOKEN, null);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Inception");
    }
    @Test
    void search_blankQuery_shouldReturnEmptyResult() {
        var result = proxyService.search(TOKEN, "  ");
        assertThat(result.getTotalResults()).isZero();
        assertThat(result.getChannels()).isEmpty();
        verifyNoInteractions(xtreamApiClient);
    }
}