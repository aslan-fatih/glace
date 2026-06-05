package com.glace.backend.controller;

import com.glace.backend.dto.CategoryDto;
import com.glace.backend.dto.SeriesDto;
import com.glace.backend.xtream.XtreamProxyService;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/series")
@RequiredArgsConstructor
@Tag(name = "Series", description = "TV series categories and episodes")
@SecurityRequirement(name = "bearerAuth")
public class SeriesController {

    private final XtreamProxyService proxyService;

    @GetMapping("/categories")
    @Operation(summary = "Get series categories")
    public ResponseEntity<List<CategoryDto>> getCategories(Authentication auth) {
        String token = (String) auth.getCredentials();
        return ResponseEntity.ok(proxyService.getSeriesCategories(token));
    }

    @GetMapping
    @Operation(summary = "Get series list, optionally filtered by category")
    public ResponseEntity<List<SeriesDto>> getSeries(
            Authentication auth,
            @RequestParam(required = false) String categoryId) {
        String token = (String) auth.getCredentials();
        return ResponseEntity.ok(proxyService.getSeries(token, categoryId));
    }

    @GetMapping("/info")
    @Operation(summary = "Get detailed series info with seasons and episodes")
    public ResponseEntity<JsonNode> getSeriesInfo(
            Authentication auth,
            @RequestParam String id) {
        String token = (String) auth.getCredentials();
        JsonNode info = proxyService.getSeriesInfo(token, id);
        if (info == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(info);
    }
}
