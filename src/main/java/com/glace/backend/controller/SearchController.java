package com.glace.backend.controller;

import com.glace.backend.dto.SearchResultDto;
import com.glace.backend.xtream.XtreamProxyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Global search across all content types")
@SecurityRequirement(name = "bearerAuth")
public class SearchController {

    private final XtreamProxyService proxyService;

    @GetMapping
    @Operation(summary = "Search across channels, movies and series")
    public ResponseEntity<SearchResultDto> search(
            Authentication auth,
            @RequestParam String q) {
        String token = (String) auth.getCredentials();
        return ResponseEntity.ok(proxyService.search(token, q));
    }
}
