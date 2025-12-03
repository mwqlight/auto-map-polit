package com.quantum.gis.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class GeoDatasetDTO {
    
    private Long id;
    
    private String name;
    
    private String description;
    
    private String dataType;
    
    private String coordinateSystem;
    
    private String boundingBox;
    
    private Long fileSize;
    
    private Long recordCount;
    
    private String tags;
    
    private List<DatasetVersionDTO> versions;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private Boolean isActive;
}