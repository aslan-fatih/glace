package com.glace.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResultDto {
    private List<ChannelDto> channels;
    private List<MovieDto> movies;
    private List<SeriesDto> series;
    private String query;
    private int totalResults;
}
