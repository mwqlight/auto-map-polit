package com.quantum.gis.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quantum.gis.entity.GeoDataset;
import com.quantum.gis.entity.DatasetVersion;
import com.quantum.gis.repository.GeoDatasetRepository;
import com.quantum.gis.repository.DatasetVersionRepository;
import com.quantum.gis.service.GISDataService;
import org.geotools.data.DataStore;
import org.geotools.data.DataStoreFinder;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.data.simple.SimpleFeatureSource;
import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Envelope;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.feature.type.Name;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.NoSuchAuthorityCodeException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
@Transactional
public class GISDataServiceImpl implements GISDataService {
    
    private static final Logger logger = LoggerFactory.getLogger(GISDataServiceImpl.class);
    
    @Autowired
    private GeoDatasetRepository geoDatasetRepository;
    
    @Autowired
    private DatasetVersionRepository datasetVersionRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private final String uploadDir = System.getProperty("user.home") + "/gis_data/uploads/";
    
    public GISDataServiceImpl() {
        // 创建上传目录
        try {
            Files.createDirectories(Paths.get(uploadDir));
        } catch (IOException e) {
            logger.error("Failed to create upload directory", e);
        }
    }
    
    @Override
    public GeoDataset createDataset(String name, String description, String dataType, String coordinateSystem) {
        GeoDataset dataset = new GeoDataset();
        dataset.setName(name);
        dataset.setDescription(description);
        dataset.setDataType(dataType);
        dataset.setCoordinateSystem(coordinateSystem);
        dataset.setIsActive(true);
        
        return geoDatasetRepository.save(dataset);
    }
    
    @Override
    public DatasetVersion uploadDatasetFile(Long datasetId, MultipartFile file) {
        Optional<GeoDataset> datasetOpt = geoDatasetRepository.findById(datasetId);
        if (!datasetOpt.isPresent()) {
            throw new RuntimeException("Dataset not found with id: " + datasetId);
        }
        
        GeoDataset dataset = datasetOpt.get();
        
        try {
            // 保存文件到磁盘
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);
            Files.write(filePath, file.getBytes());
            
            // 创建新的数据集版本
            DatasetVersion version = new DatasetVersion();
            version.setDataset(dataset);
            version.setVersionNumber(generateVersionNumber(datasetId));
            version.setFilePath(filePath.toString());
            version.setFileSize(file.getSize());
            version.setProcessingStatus("PENDING");
            
            DatasetVersion savedVersion = datasetVersionRepository.save(version);
            
            // 异步处理文件
            processFileInBackground(savedVersion, filePath, dataset);
            
            return savedVersion;
        } catch (IOException e) {
            logger.error("Failed to upload file", e);
            throw new RuntimeException("Failed to upload file", e);
        }
    }
    
    @Override
    public Optional<GeoDataset> getDatasetById(Long id) {
        return geoDatasetRepository.findByIdAndIsActiveTrue(id);
    }
    
    @Override
    public List<GeoDataset> getAllDatasets() {
        return geoDatasetRepository.findByIsActiveTrue();
    }
    
    @Override
    public List<DatasetVersion> getDatasetVersions(Long datasetId) {
        return datasetVersionRepository.findByDatasetIdOrderByCreatedAtDesc(datasetId);
    }
    
    @Override
    public Optional<DatasetVersion> getLatestVersion(Long datasetId) {
        return datasetVersionRepository.findFirstByDatasetIdOrderByCreatedAtDesc(datasetId);
    }
    
    @Override
    public boolean deleteDataset(Long id) {
        Optional<GeoDataset> datasetOpt = geoDatasetRepository.findById(id);
        if (!datasetOpt.isPresent()) {
            return false;
        }
        
        GeoDataset dataset = datasetOpt.get();
        dataset.setIsActive(false);
        geoDatasetRepository.save(dataset);
        return true;
    }
    
    private String generateVersionNumber(Long datasetId) {
        List<DatasetVersion> versions = datasetVersionRepository.findByDatasetIdOrderByCreatedAtDesc(datasetId);
        int nextVersion = versions.size() + 1;
        return "v" + nextVersion;
    }
    
    private void processFileInBackground(DatasetVersion version, Path filePath, GeoDataset dataset) {
        // 在实际应用中，这应该使用线程池或消息队列来异步处理
        new Thread(() -> {
            try {
                version.setProcessingStatus("PROCESSING");
                datasetVersionRepository.save(version);
                
                // 处理不同类型的GIS文件
                String fileName = filePath.getFileName().toString();
                if (fileName.endsWith(".geojson")) {
                    processGeoJsonFile(version, filePath, dataset);
                } else if (fileName.endsWith(".shp")) {
                    processShapeFile(version, filePath, dataset);
                }
                
                version.setProcessingStatus("COMPLETED");
                version.setCompletedAt(new Date().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
                datasetVersionRepository.save(version);
            } catch (Exception e) {
                logger.error("Failed to process file", e);
                version.setProcessingStatus("FAILED");
                version.setProcessingMessage(e.getMessage());
                datasetVersionRepository.save(version);
            }
        }).start();
    }
    
    private void processGeoJsonFile(DatasetVersion version, Path filePath, GeoDataset dataset) throws IOException {
        // 处理GeoJSON文件
        File file = filePath.toFile();
        
        // 这里可以添加GeoJSON文件的具体处理逻辑
        // 例如解析要素数量、计算边界框等
        
        // 示例：计算文件大小和记录数
        long fileSize = file.length();
        version.setFileSize(fileSize);
        
        // 更新数据集信息
        dataset.setFileSize(fileSize);
        geoDatasetRepository.save(dataset);
    }
    
    private void processShapeFile(DatasetVersion version, Path filePath, GeoDataset dataset) throws IOException {
        // 处理Shape文件
        File file = filePath.toFile();
        
        Map<String, Object> map = new HashMap<>();
        map.put("url", file.toURI().toURL());
        
        try {
            DataStore dataStore = DataStoreFinder.getDataStore(map);
            if (dataStore == null) {
                throw new RuntimeException("Failed to create datastore for shapefile");
            }
            
            String[] typeNames = dataStore.getTypeNames();
            if (typeNames.length == 0) {
                throw new RuntimeException("No feature types found in shapefile");
            }
            
            String typeName = typeNames[0];
            SimpleFeatureSource source = dataStore.getFeatureSource(typeName);
            SimpleFeatureCollection collection = source.getFeatures();
            
            // 计算边界框
            ReferencedEnvelope bounds = collection.getBounds();
            if (bounds != null) {
                Map<String, Double> bbox = new HashMap<>();
                bbox.put("minx", bounds.getMinX());
                bbox.put("miny", bounds.getMinY());
                bbox.put("maxx", bounds.getMaxX());
                bbox.put("maxy", bounds.getMaxY());
                
                String bboxJson = objectMapper.writeValueAsString(bbox);
                dataset.setBoundingBox(bboxJson);
            }
            
            // 获取坐标系
            CoordinateReferenceSystem crs = collection.getSchema().getCoordinateReferenceSystem();
            if (crs != null) {
                String crsName = CRS.lookupIdentifier(crs, true);
                dataset.setCoordinateSystem(crsName);
            }
            
            // 计算记录数
            int count = collection.size();
            dataset.setRecordCount((long) count);
            
            // 更新版本信息
            version.setFileSize(file.length());
            
            // 更新数据集信息
            geoDatasetRepository.save(dataset);
            
            dataStore.dispose();
        } catch (Exception e) {
            logger.error("Failed to process shapefile", e);
            throw new RuntimeException("Failed to process shapefile", e);
        }
    }
}