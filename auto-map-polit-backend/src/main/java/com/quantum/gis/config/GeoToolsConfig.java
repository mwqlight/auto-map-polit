package com.quantum.gis.config;

import org.geotools.referencing.CRS;
import org.geotools.referencing.factory.ReferencingFactoryContainer;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeoToolsConfig {

    @Bean
    public CoordinateReferenceSystem wgs84CRS() throws FactoryException {
        return CRS.decode("EPSG:4326");
    }

    @Bean
    public CoordinateReferenceSystem webMercatorCRS() throws FactoryException {
        return CRS.decode("EPSG:3857");
    }

    @Bean
    public ReferencingFactoryContainer referencingFactoryContainer() {
        return ReferencingFactoryContainer.instance();
    }
}