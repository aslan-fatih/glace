package com.glace.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeriesDto {
    private String seriesId;
    private String name;
    private String cover;
    private String categoryId;
    private String rating;
    private String plot;
    private String cast;
    private String director;
    private String genre;
    private String releaseDate;
    private int episodeRunTime;
}
