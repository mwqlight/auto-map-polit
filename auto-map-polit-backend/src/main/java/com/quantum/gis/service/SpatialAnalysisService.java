package com.quantum.gis.service;

import org.locationtech.jts.geom.Geometry;

import java.util.Map;

public interface SpatialAnalysisService {
    
    /**
     * 缓冲区分析
     * @param geometry 输入几何体
     * @param distance 缓冲距离
     * @return 缓冲区几何体
     */
    Geometry bufferAnalysis(Geometry geometry, double distance);
    
    /**
     * 叠加分析 - 相交
     * @param geom1 几何体1
     * @param geom2 几何体2
     * @return 相交部分
     */
    Geometry intersectionAnalysis(Geometry geom1, Geometry geom2);
    
    /**
     * 叠加分析 - 并集
     * @param geom1 几何体1
     * @param geom2 几何体2
     * @return 并集
     */
    Geometry unionAnalysis(Geometry geom1, Geometry geom2);
    
    /**
     * 叠加分析 - 差集
     * @param geom1 几何体1
     * @param geom2 几何体2
     * @return 差集
     */
    Geometry differenceAnalysis(Geometry geom1, Geometry geom2);
    
    /**
     * 计算几何体面积
     * @param geometry 几何体
     * @return 面积
     */
    double calculateArea(Geometry geometry);
    
    /**
     * 计算几何体长度
     * @param geometry 几何体
     * @return 长度
     */
    double calculateLength(Geometry geometry);
    
    /**
     * 计算几何体中心点
     * @param geometry 几何体
     * @return 中心点
     */
    Geometry calculateCentroid(Geometry geometry);
    
    /**
     * 最近邻分析
     * @param geom1 几何体1
     * @param geom2 几何体2
     * @return 距离
     */
    double nearestNeighborAnalysis(Geometry geom1, Geometry geom2);
}