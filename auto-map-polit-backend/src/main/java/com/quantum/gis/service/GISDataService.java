package com.quantum.gis.service;

import com.quantum.gis.entity.GeoDataset;
import com.quantum.gis.entity.DatasetVersion;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface GISDataService {
    
    GeoDataset createDataset(String name, String description, String dataType, String coordinateSystem);
    
    DatasetVersion uploadDatasetFile(Long datasetId, MultipartFile file);
    
    Optional<GeoDataset> getDatasetById(Long id);
    
    List<GeoDataset> getAllDatasets();
    
    List<DatasetVersion> getDatasetVersions(Long datasetId);
    
    Optional<DatasetVersion> getLatestVersion(Long datasetId);
    
    boolean deleteDataset(Long id);
}