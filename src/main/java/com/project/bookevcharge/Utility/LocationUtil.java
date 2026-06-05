package com.project.bookevcharge.Utility;

import org.springframework.stereotype.Component;

@Component
public class LocationUtil {
    
    private static final double EARTH_RADIUS_KM = 6371;
    
    /**
     * Calculate distance between two coordinates using Haversine formula
     * @param lat1 Latitude of first point
     * @param lon1 Longitude of first point
     * @param lat2 Latitude of second point
     * @param lon2 Longitude of second point
     * @return Distance in kilometers
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = EARTH_RADIUS_KM * c;
        
        return Math.round(distance * 100.0) / 100.0; // Round to 2 decimal places
    }
    
    /**
     * Validate coordinates
     * @param latitude Latitude value
     * @param longitude Longitude value
     * @return true if valid, false otherwise
     */
    public static boolean isValidCoordinate(Double latitude, Double longitude) {
        return latitude != null && longitude != null &&
                latitude >= -90 && latitude <= 90 &&
                longitude >= -180 && longitude <= 180;
    }
    
    /**
     * Parse location string to coordinates
     * Supports formats like "40.7128,-74.0060"
     * @param locationString Location in string format
     * @return Array with [latitude, longitude] or null if invalid
     */
    public static Double[] parseLocationString(String locationString) {
        try {
            String[] parts = locationString.trim().split(",");
            if (parts.length != 2) {
                return null;
            }
            
            double latitude = Double.parseDouble(parts[0].trim());
            double longitude = Double.parseDouble(parts[1].trim());
            
            if (isValidCoordinate(latitude, longitude)) {
                return new Double[]{latitude, longitude};
            }
        } catch (NumberFormatException e) {
            // Invalid format
        }
        return null;
    }
}

