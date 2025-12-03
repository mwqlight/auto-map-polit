package com.quantum.gis.repository;

import com.quantum.gis.entity.GeoDataset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GeoDatasetRepository extends JpaRepository<GeoDataset, Long>, JpaSpecificationExecutor<GeoDataset> {
    
    List<GeoDataset> findByIsActiveTrue();
    
    Optional<GeoDataset> findByIdAndIsActiveTrue(Long id);
    
    List<GeoDataset> findByNameContainingIgnoreCaseAndIsActiveTrue(String name);
}