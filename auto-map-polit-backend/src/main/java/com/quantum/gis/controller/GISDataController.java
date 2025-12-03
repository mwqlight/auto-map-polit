package com.quantum.gis.controller;

import com.quantum.gis.dto.GeoDatasetDTO;
import com.quantum.gis.dto.DatasetVersionDTO;
import com.quantum.gis.entity.GeoDataset;
import com.quantum.gis.entity.DatasetVersion;
import com.quantum.gis.service.GISDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/gis/data")
@CrossOrigin(origins = "*")
public class GISDataController {
    
    @Autowired
    private GISDataService gisDataService;
    
    @PostMapping("/datasets")
    public ResponseEntity<GeoDatasetDTO> createDataset(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam String dataType,
            @RequestParam(required = false) String coordinateSystem) {
        
        GeoDataset dataset = gisDataService.createDataset(name, description, dataType, coordinateSystem);
        GeoDatasetDTO dto = convertToDTO(dataset);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }
    
    @PostMapping("/datasets/{datasetId}/upload")
    public ResponseEntity<DatasetVersionDTO> uploadDatasetFile(
            @PathVariable Long datasetId,
            @RequestParam("file") MultipartFile file) {
        
        DatasetVersion version = gisDataService.uploadDatasetFile(datasetId, file);
        DatasetVersionDTO dto = convertToDTO(version);
        return new ResponseEntity<>(dto, HttpStatus.CREATED);
    }
    
    @GetMapping("/datasets")
    public ResponseEntity<List<GeoDatasetDTO>> getAllDatasets() {
        List<GeoDataset> datasets = gisDataService.getAllDatasets();
        List<GeoDatasetDTO> dtos = datasets.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new ResponseEntity<>(dtos, HttpStatus.OK);
    }
    
    @GetMapping("/datasets/{id}")
    public ResponseEntity<GeoDatasetDTO> getDatasetById(@PathVariable Long id) {
        Optional<GeoDataset> dataset = gisDataService.getDatasetById(id);
        if (dataset.isPresent()) {
            GeoDatasetDTO dto = convertToDTO(dataset.get());
            return new ResponseEntity<>(dto, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    
    @GetMapping("/datasets/{datasetId}/versions")
    public ResponseEntity<List<DatasetVersionDTO>> getDatasetVersions(@PathVariable Long datasetId) {
        List<DatasetVersion> versions = gisDataService.getDatasetVersions(datasetId);
        List<DatasetVersionDTO> dtos = versions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new ResponseEntity<>(dtos, HttpStatus.OK);
    }
    
    @DeleteMapping("/datasets/{id}")
    public ResponseEntity<Void> deleteDataset(@PathVariable Long id) {
        boolean deleted = gisDataService.deleteDataset(id);
        if (deleted) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    
    private GeoDatasetDTO convertToDTO(GeoDataset dataset) {
        GeoDatasetDTO dto = new GeoDatasetDTO();
        dto.setId(dataset.getId());
        dto.setName(dataset.getName());
        dto.setDescription(dataset.getDescription());
        dto.setDataType(dataset.getDataType());
        dto.setCoordinateSystem(dataset.getCoordinateSystem());
        dto.setBoundingBox(dataset.getBoundingBox());
        dto.setFileSize(dataset.getFileSize());
        dto.setRecordCount(dataset.getRecordCount());
        dto.setTags(dataset.getTags());
        dto.setCreatedAt(dataset.getCreatedAt());
        dto.setUpdatedAt(dataset.getUpdatedAt());
        dto.setIsActive(dataset.getIsActive());
        
        // Convert versions if they exist
        if (dataset.getVersions() != null) {
            List<DatasetVersionDTO> versionDTOs = dataset.getVersions().stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            dto.setVersions(versionDTOs);
        }
        
        return dto;
    }
    
    private DatasetVersionDTO convertToDTO(DatasetVersion version) {
        DatasetVersionDTO dto = new DatasetVersionDTO();
        dto.setId(version.getId());
        dto.setDatasetId(version.getDataset().getId());
        dto.setVersionNumber(version.getVersionNumber());
        dto.setDescription(version.getDescription());
        dto.setFileSize(version.getFileSize());
        dto.setChecksum(version.getChecksum());
        dto.setProcessingStatus(version.getProcessingStatus());
        dto.setProcessingMessage(version.getProcessingMessage());
        dto.setCreatedAt(version.getCreatedAt());
        dto.setCompletedAt(version.getCompletedAt());
        return dto;
    }
}