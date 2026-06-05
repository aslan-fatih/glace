package com.glace.backend.controller;

import com.glace.backend.auth.JwtService;
import com.glace.backend.auth.XtreamCredentials;
import com.glace.backend.xtream.XtreamApiClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

@RestController
@RequestMapping("/api/v1/stream")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Stream Proxy", description = "Proxied stream endpoints — source URL is never exposed to frontend")
@SecurityRequirement(name = "bearerAuth")
public class StreamController {

    private final JwtService jwtService;
    private final XtreamApiClient xtreamApiClient;

    private static final int MAX_REDIRECTS = 5;

    /**
     * Proxy a live/vod/series stream.
     * type: live | movie | series
     * streamId: numeric stream id
     * ext: ts | m3u8 (optional, defaults to ts for live)
     */
    @GetMapping("/{type}/{streamId}")
    @Operation(summary = "Proxy a stream through backend (hides source URL)")
    public ResponseEntity<StreamingResponseBody> proxyStream(
            Authentication auth,
            HttpServletRequest request,
            @PathVariable String type,
            @PathVariable String streamId,
            @RequestParam(defaultValue = "ts") String ext) {

        String token = (String) auth.getCredentials();
        XtreamCredentials creds = jwtService.extractCredentials(token);

        String streamUrl = xtreamApiClient.buildStreamUrl(
                creds.host(), creds.username(), creds.password(), type, streamId, ext);

        log.debug("Proxying stream: type={} id={} ext={} url={}", type, streamId, ext, streamUrl);

        // Forward Range header if present
        String rangeHeader = request.getHeader(HttpHeaders.RANGE);

        // Open connection with manual redirect following
        HttpURLConnection conn;
        int upstreamStatus;
        try {
            conn = openWithRedirects(streamUrl, rangeHeader, MAX_REDIRECTS);
            upstreamStatus = conn.getResponseCode();
        } catch (Exception e) {
            log.error("Failed to connect to upstream for {}/{}: {}", type, streamId, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        }

        log.debug("Upstream status {} for {}", upstreamStatus, streamUrl);

        // Determine content type
        String upstreamContentType = conn.getContentType();
        MediaType contentType;
        try {
            contentType = (upstreamContentType != null && !upstreamContentType.isBlank())
                    ? MediaType.parseMediaType(upstreamContentType.split(";")[0].trim())
                    : (ext.equalsIgnoreCase("m3u8")
                    ? MediaType.parseMediaType("application/x-mpegurl")
                    : MediaType.parseMediaType("video/mp2t"));
        } catch (Exception e) {
            contentType = MediaType.parseMediaType("video/mp2t");
        }

        // Build response headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(contentType);
        headers.set(HttpHeaders.CACHE_CONTROL, "no-cache");
        headers.set(HttpHeaders.ACCEPT_RANGES, "bytes");

        String contentRange = conn.getHeaderField(HttpHeaders.CONTENT_RANGE);
        if (contentRange != null) headers.set(HttpHeaders.CONTENT_RANGE, contentRange);

        long contentLength = conn.getContentLengthLong();
        if (contentLength > 0) headers.setContentLength(contentLength);

        HttpStatus status = switch (upstreamStatus) {
            case 200 -> HttpStatus.OK;
            case 206 -> HttpStatus.PARTIAL_CONTENT;
            default -> {
                log.warn("Upstream returned non-standard HTTP {} for {}/{}, proxying anyway", upstreamStatus, type, streamId);
                yield HttpStatus.OK; // proxy the body regardless
            }
        };

        final HttpURLConnection finalConn = conn;
        StreamingResponseBody body = outputStream -> {
            try {
                InputStream in = finalConn.getResponseCode() >= 400
                        ? finalConn.getErrorStream()
                        : finalConn.getInputStream();
                if (in == null) return;
                try (in) {
                    byte[] buf = new byte[8192];
                    int read;
                    while ((read = in.read(buf)) != -1) {
                        outputStream.write(buf, 0, read);
                        outputStream.flush();
                    }
                }
            } catch (Exception e) {
                log.warn("Stream interrupted for {}/{}: {}", type, streamId, e.getMessage());
            } finally {
                finalConn.disconnect();
            }
        };

        return ResponseEntity.status(status).headers(headers).body(body);
    }

    private HttpURLConnection openWithRedirects(String url, String rangeHeader, int maxRedirects) throws Exception {
        String currentUrl = url;
        for (int i = 0; i <= maxRedirects; i++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(currentUrl).openConnection();
            conn.setInstanceFollowRedirects(false); // manual redirect handling
            conn.setConnectTimeout(10_000);
            conn.setReadTimeout(60_000);
            conn.setRequestProperty("User-Agent", "GlaceIPTV/1.0");
            if (rangeHeader != null) {
                conn.setRequestProperty(HttpHeaders.RANGE, rangeHeader);
            }

            int status = conn.getResponseCode();

            if (status == HttpURLConnection.HTTP_MOVED_PERM
                    || status == HttpURLConnection.HTTP_MOVED_TEMP
                    || status == 307 || status == 308) {
                String location = conn.getHeaderField("Location");
                conn.disconnect();
                if (location == null || location.isBlank()) {
                    throw new Exception("Redirect with no Location header from " + currentUrl);
                }
                // Resolve relative redirects
                if (!location.startsWith("http")) {
                    URL base = new URL(currentUrl);
                    location = new URL(base, location).toString();
                }
                log.debug("Redirect {} -> {}", currentUrl, location);
                currentUrl = location;
            } else {
                return conn;
            }
        }
        throw new Exception("Too many redirects for " + url);
    }
}
