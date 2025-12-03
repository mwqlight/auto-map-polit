package com.quantum.gis.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DatasetVersionDTO {
    
    private Long id;
    
    private Long datasetId;
    
    private String versionNumber;
    
    private String description;
    
    private Long fileSize;
    
    private String checksum;
    
    private String processingStatus;
    
    private String processingMessage;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime completedAt;
}