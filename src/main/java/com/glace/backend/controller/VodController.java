package com.glace.backend.controller;

import com.glace.backend.dto.CategoryDto;
import com.glace.backend.dto.MovieDto;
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
@RequestMapping("/api/v1/vod")
@RequiredArgsConstructor
@Tag(name = "VOD / Movies", description = "Video on demand categories and movies")
@SecurityRequirement(name = "bearerAuth")
public class VodController {

    private final XtreamProxyService proxyService;

    @GetMapping("/categories")
    @Operation(summary = "Get VOD categories")
    public ResponseEntity<List<CategoryDto>> getCategories(Authentication auth) {
        String token = (String) auth.getCredentials();
        return ResponseEntity.ok(proxyService.getVodCategories(token));
    }

    @GetMapping("/movies")
    @Operation(summary = "Get movies, optionally filtered by category")
    public ResponseEntity<List<MovieDto>> getMovies(
            Authentication auth,
            @RequestParam(required = false) String categoryId) {
        String token = (String) auth.getCredentials();
        return ResponseEntity.ok(proxyService.getVodStreams(token, categoryId));
    }

    @GetMapping("/info")
    @Operation(summary = "Get detailed movie info")
    public ResponseEntity<MovieDto> getMovieInfo(
            Authentication auth,
            @RequestParam String id) {
        String token = (String) auth.getCredentials();
        MovieDto movie = proxyService.getVodInfo(token, id);
        if (movie == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(movie);
    }
}
