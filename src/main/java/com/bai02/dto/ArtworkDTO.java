package com.bai02.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ArtworkDTO {
    private Long id;
    private String title;
    private String description;
    private boolean isPublished;
    private String ownerUsername;
}
