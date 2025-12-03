package com.quantum.gis.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "dataset_version")
@EqualsAndHashCode(callSuper = true)
public class DatasetVersion extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dataset_id", nullable = false)
    private GeoDataset dataset;
    
    @Column(name = "version_number", nullable = false)
    private String versionNumber;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "file_path")
    private String filePath;
    
    @Column(name = "file_size")
    private Long fileSize;
    
    @Column(name = "checksum")
    private String checksum;
    
    @Column(name = "processing_status")
    private String processingStatus; // PENDING, PROCESSING, COMPLETED, FAILED
    
    @Column(name = "processing_message")
    private String processingMessage;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
}