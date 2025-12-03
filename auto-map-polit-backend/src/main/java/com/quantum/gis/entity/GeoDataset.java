package com.quantum.gis.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "geo_dataset")
@EqualsAndHashCode(callSuper = true)
public class GeoDataset extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "data_type", nullable = false)
    private String dataType; // POINT, LINE, POLYGON, RASTER, etc.
    
    @Column(name = "coordinate_system")
    private String coordinateSystem; // EPSG code
    
    @Column(name = "bbox")
    private String boundingBox; // JSON format: {"minx": 0, "miny": 0, "maxx": 100, "maxy": 100}
    
    @Column(name = "file_path")
    private String filePath;
    
    @Column(name = "file_size")
    private Long fileSize;
    
    @Column(name = "record_count")
    private Long recordCount;
    
    @Column(name = "tags")
    private String tags; // JSON array of tags
    
    @OneToMany(mappedBy = "dataset", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DatasetVersion> versions;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
}