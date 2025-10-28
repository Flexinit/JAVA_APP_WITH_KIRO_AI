package com.weather.model;

import java.util.Objects;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Location model for handling geographic coordinates and address information.
 * Used for weather data location references and map integration.
 */
public class Location {
    
    @NotBlank(message = "Location name cannot be blank")
    @Size(max = 255, message = "Location name cannot exceed 255 characters")
    private String name;
    
    @Size(max = 100, message = "Country name cannot exceed 100 characters")
    private String country;
    
    @Size(max = 100, message = "State name cannot exceed 100 characters")
    private String state;
    
    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90 degrees")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90 degrees")
    private Double latitude;
    
    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180 degrees")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180 degrees")
    private Double longitude;
    
    // Default constructor
    public Location() {
    }
    
    // Constructor with required fields
    public Location(String name, Double latitude, Double longitude) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    
    // Constructor with all fields
    public Location(String name, String country, String state, Double latitude, Double longitude) {
        this.name = name;
        this.country = country;
        this.state = state;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    
    /**
     * Validates if the coordinates are within valid geographic ranges.
     * @return true if coordinates are valid, false otherwise
     */
    public boolean isValidCoordinates() {
        return latitude != null && longitude != null &&
               latitude >= -90.0 && latitude <= 90.0 &&
               longitude >= -180.0 && longitude <= 180.0;
    }
    
    /**
     * Calculates the distance between this location and another location using Haversine formula.
     * @param other the other location
     * @return distance in kilometers
     */
    public double distanceTo(Location other) {
        if (other == null || !this.isValidCoordinates() || !other.isValidCoordinates()) {
            throw new IllegalArgumentException("Invalid coordinates for distance calculation");
        }
        
        final double EARTH_RADIUS_KM = 6371.0;
        
        double lat1Rad = Math.toRadians(this.latitude);
        double lat2Rad = Math.toRadians(other.latitude);
        double deltaLatRad = Math.toRadians(other.latitude - this.latitude);
        double deltaLonRad = Math.toRadians(other.longitude - this.longitude);
        
        double a = Math.sin(deltaLatRad / 2) * Math.sin(deltaLatRad / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(deltaLonRad / 2) * Math.sin(deltaLonRad / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS_KM * c;
    }
    
    /**
     * Returns a formatted address string combining available location components.
     * @return formatted address string
     */
    public String getFormattedAddress() {
        StringBuilder address = new StringBuilder();
        
        if (name != null && !name.trim().isEmpty()) {
            address.append(name.trim());
        }
        
        if (state != null && !state.trim().isEmpty()) {
            if (address.length() > 0) {
                address.append(", ");
            }
            address.append(state.trim());
        }
        
        if (country != null && !country.trim().isEmpty()) {
            if (address.length() > 0) {
                address.append(", ");
            }
            address.append(country.trim());
        }
        
        return address.toString();
    }
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public String getState() {
        return state;
    }
    
    public void setState(String state) {
        this.state = state;
    }
    
    public Double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    
    public Double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Location location = (Location) o;
        return Objects.equals(name, location.name) &&
               Objects.equals(country, location.country) &&
               Objects.equals(state, location.state) &&
               Objects.equals(latitude, location.latitude) &&
               Objects.equals(longitude, location.longitude);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(name, country, state, latitude, longitude);
    }
    
    @Override
    public String toString() {
        return "Location{" +
               "name='" + name + '\'' +
               ", country='" + country + '\'' +
               ", state='" + state + '\'' +
               ", latitude=" + latitude +
               ", longitude=" + longitude +
               '}';
    }
}