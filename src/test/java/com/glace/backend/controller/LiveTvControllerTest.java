package com.glace.backend.controller;
import com.glace.backend.auth.JwtAuthFilter;
import com.glace.backend.auth.JwtService;
import com.glace.backend.config.SecurityConfig;
import com.glace.backend.dto.CategoryDto;
import com.glace.backend.dto.ChannelDto;
import com.glace.backend.dto.EpgDto;
import com.glace.backend.xtream.XtreamProxyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@WebMvcTest(LiveTvController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class})
@TestPropertySource(properties = "cors.allowed-origins=http://localhost:5173")
class LiveTvControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private XtreamProxyService proxyService;
    @MockitoBean
    private JwtService jwtService;
    private static final String TOKEN = "test.jwt.token";
    private UsernamePasswordAuthenticationToken fakeAuth() {
        return new UsernamePasswordAuthenticationToken("user", TOKEN, List.of());
    }
    @Test
    void getCategories_authenticated_returns200() throws Exception {
        CategoryDto cat = new CategoryDto();
        cat.setCategoryId("1");
        cat.setCategoryName("Sports");
        when(proxyService.getLiveCategories(TOKEN)).thenReturn(List.of(cat));
        mockMvc.perform(get("/api/v1/live/categories")
                        .with(authentication(fakeAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoryName").value("Sports"));
    }
    @Test
    void getCategories_unauthenticated_returns4xx() throws Exception {
        mockMvc.perform(get("/api/v1/live/categories"))
                .andExpect(status().is4xxClientError());
    }
    @Test
    void getStreams_withCategoryId_returns200() throws Exception {
        ChannelDto ch = new ChannelDto();
        ch.setStreamId("42");
        ch.setName("CNN");
        when(proxyService.getLiveStreams(TOKEN, "1")).thenReturn(List.of(ch));
        mockMvc.perform(get("/api/v1/live/streams?categoryId=1")
                        .with(authentication(fakeAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].streamId").value("42"));
    }
    @Test
    void getEpg_authenticated_returns200() throws Exception {
        EpgDto epg = new EpgDto();
        epg.setTitle("News at 10");
        when(proxyService.getEpg(TOKEN, "42", 4)).thenReturn(List.of(epg));
        mockMvc.perform(get("/api/v1/live/epg/42")
                        .with(authentication(fakeAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("News at 10"));
    }
}