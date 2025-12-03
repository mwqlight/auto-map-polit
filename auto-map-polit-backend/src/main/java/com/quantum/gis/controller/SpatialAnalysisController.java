package com.quantum.gis.controller;

import com.quantum.gis.service.SpatialAnalysisService;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.locationtech.jts.io.WKTWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/gis/analysis")
@CrossOrigin(origins = "*")
public class SpatialAnalysisController {
    
    @Autowired
    private SpatialAnalysisService spatialAnalysisService;
    
    @PostMapping("/buffer")
    public ResponseEntity<Map<String, Object>> bufferAnalysis(
            @RequestParam String wkt,
            @RequestParam double distance) {
        
        try {
            WKTReader reader = new WKTReader();
            Geometry geometry = reader.read(wkt);
            
            Geometry result = spatialAnalysisService.bufferAnalysis(geometry, distance);
            
            WKTWriter writer = new WKTWriter();
            String resultWkt = writer.write(result);
            
            Map<String, Object> response = new HashMap<>();
            response.put("result", resultWkt);
            response.put("success", true);
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (ParseException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Invalid WKT format: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Analysis failed: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping("/intersection")
    public ResponseEntity<Map<String, Object>> intersectionAnalysis(
            @RequestParam String wkt1,
            @RequestParam String wkt2) {
        
        try {
            WKTReader reader = new WKTReader();
            Geometry geom1 = reader.read(wkt1);
            Geometry geom2 = reader.read(wkt2);
            
            Geometry result = spatialAnalysisService.intersectionAnalysis(geom1, geom2);
            
            WKTWriter writer = new WKTWriter();
            String resultWkt = writer.write(result);
            
            Map<String, Object> response = new HashMap<>();
            response.put("result", resultWkt);
            response.put("success", true);
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (ParseException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Invalid WKT format: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Analysis failed: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping("/union")
    public ResponseEntity<Map<String, Object>> unionAnalysis(
            @RequestParam String wkt1,
            @RequestParam String wkt2) {
        
        try {
            WKTReader reader = new WKTReader();
            Geometry geom1 = reader.read(wkt1);
            Geometry geom2 = reader.read(wkt2);
            
            Geometry result = spatialAnalysisService.unionAnalysis(geom1, geom2);
            
            WKTWriter writer = new WKTWriter();
            String resultWkt = writer.write(result);
            
            Map<String, Object> response = new HashMap<>();
            response.put("result", resultWkt);
            response.put("success", true);
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (ParseException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Invalid WKT format: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Analysis failed: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping("/difference")
    public ResponseEntity<Map<String, Object>> differenceAnalysis(
            @RequestParam String wkt1,
            @RequestParam String wkt2) {
        
        try {
            WKTReader reader = new WKTReader();
            Geometry geom1 = reader.read(wkt1);
            Geometry geom2 = reader.read(wkt2);
            
            Geometry result = spatialAnalysisService.differenceAnalysis(geom1, geom2);
            
            WKTWriter writer = new WKTWriter();
            String resultWkt = writer.write(result);
            
            Map<String, Object> response = new HashMap<>();
            response.put("result", resultWkt);
            response.put("success", true);
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (ParseException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Invalid WKT format: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Analysis failed: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping("/measure/area")
    public ResponseEntity<Map<String, Object>> calculateArea(@RequestParam String wkt) {
        try {
            WKTReader reader = new WKTReader();
            Geometry geometry = reader.read(wkt);
            
            double area = spatialAnalysisService.calculateArea(geometry);
            
            Map<String, Object> response = new HashMap<>();
            response.put("area", area);
            response.put("success", true);
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (ParseException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Invalid WKT format: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Area calculation failed: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping("/measure/length")
    public ResponseEntity<Map<String, Object>> calculateLength(@RequestParam String wkt) {
        try {
            WKTReader reader = new WKTReader();
            Geometry geometry = reader.read(wkt);
            
            double length = spatialAnalysisService.calculateLength(geometry);
            
            Map<String, Object> response = new HashMap<>();
            response.put("length", length);
            response.put("success", true);
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (ParseException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Invalid WKT format: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Length calculation failed: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping("/measure/centroid")
    public ResponseEntity<Map<String, Object>> calculateCentroid(@RequestParam String wkt) {
        try {
            WKTReader reader = new WKTReader();
            Geometry geometry = reader.read(wkt);
            
            Geometry centroid = spatialAnalysisService.calculateCentroid(geometry);
            
            WKTWriter writer = new WKTWriter();
            String centroidWkt = writer.write(centroid);
            
            Map<String, Object> response = new HashMap<>();
            response.put("centroid", centroidWkt);
            response.put("success", true);
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (ParseException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Invalid WKT format: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Centroid calculation failed: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping("/distance")
    public ResponseEntity<Map<String, Object>> nearestNeighborAnalysis(
            @RequestParam String wkt1,
            @RequestParam String wkt2) {
        
        try {
            WKTReader reader = new WKTReader();
            Geometry geom1 = reader.read(wkt1);
            Geometry geom2 = reader.read(wkt2);
            
            double distance = spatialAnalysisService.nearestNeighborAnalysis(geom1, geom2);
            
            Map<String, Object> response = new HashMap<>();
            response.put("distance", distance);
            response.put("success", true);
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (ParseException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Invalid WKT format: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Distance calculation failed: " + e.getMessage());
            error.put("success", false);
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}