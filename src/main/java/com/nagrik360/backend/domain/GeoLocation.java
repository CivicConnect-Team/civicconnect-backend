package com.nagrik360.backend.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.util.Arrays;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GeoLocation {
    @JsonProperty("type")
    private String type = "Point";
    
    @JsonProperty("coordinates")
    private List<Double> coordinates; // [longitude, latitude]

    public GeoLocation(double longitude, double latitude) {
        this.type = "Point";
        // Ensure coordinates are in correct order: [longitude, latitude]
        this.coordinates = Arrays.asList(longitude, latitude);
    }
    
    // Helper method to get longitude
    public double getLongitude() {
        return coordinates != null && coordinates.size() > 0 ? coordinates.get(0) : 0.0;
    }
    
    // Helper method to get latitude
    public double getLatitude() {
        return coordinates != null && coordinates.size() > 1 ? coordinates.get(1) : 0.0;
    }
    
    // Convert to GeoJsonPoint for MongoDB (if needed)
    public GeoJsonPoint toGeoJsonPoint() {
        if (coordinates != null && coordinates.size() >= 2) {
            return new GeoJsonPoint(coordinates.get(0), coordinates.get(1));
        }
        return null;
    }
}