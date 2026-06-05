package com.glace.backend.controller;

import com.glace.backend.dto.CategoryDto;
import com.glace.backend.dto.ChannelDto;
import com.glace.backend.dto.EpgDto;
import com.glace.backend.xtream.XtreamProxyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/live")
@RequiredArgsConstructor
@Tag(name = "Live TV", description = "Live TV categories and streams")
@SecurityRequirement(name = "bearerAuth")
public class LiveTvController {

    private final XtreamProxyService proxyService;

    @GetMapping("/categories")
    @Operation(summary = "Get live TV categories")
    public ResponseEntity<List<CategoryDto>> getCategories(Authentication auth) {
        String token = (String) auth.getCredentials();
        return ResponseEntity.ok(proxyService.getLiveCategories(token));
    }

    @GetMapping("/streams")
    @Operation(summary = "Get live streams, optionally filtered by category")
    public ResponseEntity<List<ChannelDto>> getStreams(
            Authentication auth,
            @RequestParam(required = false) String categoryId) {
        String token = (String) auth.getCredentials();
        return ResponseEntity.ok(proxyService.getLiveStreams(token, categoryId));
    }

    @GetMapping("/epg/{streamId}")
    @Operation(summary = "Get short EPG for a stream")
    public ResponseEntity<List<EpgDto>> getEpg(
            Authentication auth,
            @PathVariable String streamId,
            @RequestParam(defaultValue = "4") int limit) {
        String token = (String) auth.getCredentials();
        return ResponseEntity.ok(proxyService.getEpg(token, streamId, limit));
    }
}
