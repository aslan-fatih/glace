package com.glace.backend.auth;

import com.glace.backend.dto.LoginRequest;
import com.glace.backend.dto.LoginResponse;
import com.glace.backend.exception.XtreamAuthException;
import com.glace.backend.xtream.XtreamApiClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private XtreamApiClient xtreamApiClient;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private LoginRequest buildRequest() {
        LoginRequest req = new LoginRequest();
        req.setHost("http://iptv.example.com");
        req.setUsername("testuser");
        req.setPassword("testpass");
        return req;
    }

    @Test
    void login_successfulAuth_returnsLoginResponse() {
        LoginRequest req = buildRequest();
        when(xtreamApiClient.authenticate(req.getHost(), req.getUsername(), req.getPassword())).thenReturn(true);
        when(jwtService.generateToken(req.getHost(), req.getUsername(), req.getPassword())).thenReturn("jwt.token.here");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);

        LoginResponse response = authService.login(req);

        assertThat(response.getToken()).isEqualTo("jwt.token.here");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getExpiresIn()).isEqualTo(86400000L);
        verify(jwtService).generateToken(req.getHost(), req.getUsername(), req.getPassword());
    }

    @Test
    void login_failedAuth_throwsXtreamAuthException() {
        LoginRequest req = buildRequest();
        when(xtreamApiClient.authenticate(req.getHost(), req.getUsername(), req.getPassword())).thenReturn(false);

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(XtreamAuthException.class)
                .hasMessageContaining("Invalid Xtream credentials");

        verifyNoInteractions(jwtService);
    }
}
