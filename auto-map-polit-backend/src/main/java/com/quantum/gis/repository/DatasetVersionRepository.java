package com.quantum.gis.repository;

import com.quantum.gis.entity.DatasetVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DatasetVersionRepository extends JpaRepository<DatasetVersion, Long>, JpaSpecificationExecutor<DatasetVersion> {
    
    List<DatasetVersion> findByDatasetIdOrderByCreatedAtDesc(Long datasetId);
    
    Optional<DatasetVersion> findFirstByDatasetIdOrderByCreatedAtDesc(Long datasetId);
}