package com.glace.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EpgDto {
    private String id;
    private String epgId;
    private String title;
    private String lang;
    private String start;
    private String end;
    private String description;
    private String channelId;
    private String startTimestamp;
    private String stopTimestamp;
    private boolean nowPlaying;
    private boolean hasArchive;
}
