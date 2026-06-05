package com.glace.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieDto {
    private String streamId;
    private String name;
    private String streamIcon;
    private String categoryId;
    private String rating;
    private String releaseDate;
    private String plot;
    private String cast;
    private String director;
    private String genre;
    private String duration;
    private String containerExtension;
}
