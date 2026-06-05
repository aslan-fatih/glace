package com.glace.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChannelDto {
    private String streamId;
    private String name;
    private String streamIcon;
    private String categoryId;
    private String epgChannelId;
    private int num;
}
