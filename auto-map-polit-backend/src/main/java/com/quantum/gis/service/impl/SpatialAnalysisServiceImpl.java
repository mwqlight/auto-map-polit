package com.quantum.gis.service.impl;

import com.quantum.gis.service.SpatialAnalysisService;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.operation.buffer.BufferOp;
import org.locationtech.jts.operation.distance.DistanceOp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SpatialAnalysisServiceImpl implements SpatialAnalysisService {
    
    private static final Logger logger = LoggerFactory.getLogger(SpatialAnalysisServiceImpl.class);
    
    @Override
    public Geometry bufferAnalysis(Geometry geometry, double distance) {
        try {
            return BufferOp.bufferOp(geometry, distance);
        } catch (Exception e) {
            logger.error("Buffer analysis failed", e);
            throw new RuntimeException("Buffer analysis failed", e);
        }
    }
    
    @Override
    public Geometry intersectionAnalysis(Geometry geom1, Geometry geom2) {
        try {
            return geom1.intersection(geom2);
        } catch (Exception e) {
            logger.error("Intersection analysis failed", e);
            throw new RuntimeException("Intersection analysis failed", e);
        }
    }
    
    @Override
    public Geometry unionAnalysis(Geometry geom1, Geometry geom2) {
        try {
            return geom1.union(geom2);
        } catch (Exception e) {
            logger.error("Union analysis failed", e);
            throw new RuntimeException("Union analysis failed", e);
        }
    }
    
    @Override
    public Geometry differenceAnalysis(Geometry geom1, Geometry geom2) {
        try {
            return geom1.difference(geom2);
        } catch (Exception e) {
            logger.error("Difference analysis failed", e);
            throw new RuntimeException("Difference analysis failed", e);
        }
    }
    
    @Override
    public double calculateArea(Geometry geometry) {
        try {
            return geometry.getArea();
        } catch (Exception e) {
            logger.error("Area calculation failed", e);
            throw new RuntimeException("Area calculation failed", e);
        }
    }
    
    @Override
    public double calculateLength(Geometry geometry) {
        try {
            return geometry.getLength();
        } catch (Exception e) {
            logger.error("Length calculation failed", e);
            throw new RuntimeException("Length calculation failed", e);
        }
    }
    
    @Override
    public Geometry calculateCentroid(Geometry geometry) {
        try {
            return geometry.getCentroid();
        } catch (Exception e) {
            logger.error("Centroid calculation failed", e);
            throw new RuntimeException("Centroid calculation failed", e);
        }
    }
    
    @Override
    public double nearestNeighborAnalysis(Geometry geom1, Geometry geom2) {
        try {
            DistanceOp distanceOp = new DistanceOp(geom1, geom2);
            return distanceOp.distance();
        } catch (Exception e) {
            logger.error("Nearest neighbor analysis failed", e);
            throw new RuntimeException("Nearest neighbor analysis failed", e);
        }
    }
}