package com.glace.backend.auth;

import com.glace.backend.dto.LoginRequest;
import com.glace.backend.dto.LoginResponse;
import com.glace.backend.exception.XtreamAuthException;
import com.glace.backend.xtream.XtreamApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final XtreamApiClient xtreamApiClient;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        log.debug("Attempting Xtream authentication for user: {} at host: {}", request.getUsername(), request.getHost());

        boolean authenticated = xtreamApiClient.authenticate(
                request.getHost(),
                request.getUsername(),
                request.getPassword()
        );

        if (!authenticated) {
            throw new XtreamAuthException("Invalid Xtream credentials or server unreachable");
        }

        String token = jwtService.generateToken(
                request.getHost(),
                request.getUsername(),
                request.getPassword()
        );

        log.info("User '{}' authenticated successfully", request.getUsername());

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationMs())
                .username(request.getUsername())
                .build();
    }
}
