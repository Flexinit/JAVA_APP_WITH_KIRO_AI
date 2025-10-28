package com.weather.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.Objects;

/**
 * Weather data model containing comprehensive weather information
 * including temperature details, atmospheric conditions, and metadata.
 */
public class WeatherData {
    
    @NotBlank(message = "Location cannot be blank")
    @Size(max = 255, message = "Location name cannot exceed 255 characters")
    private String location;
    
    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90 degrees")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90 degrees")
    private Double latitude;
    
    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180 degrees")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180 degrees")
    private Double longitude;
    
    @NotNull(message = "Temperature is required")
    @DecimalMin(value = "-273.15", message = "Temperature cannot be below absolute zero")
    @DecimalMax(value = "100.0", message = "Temperature cannot exceed 100°C")
    private Double temperature;
    
    @NotNull(message = "Feels like temperature is required")
    @DecimalMin(value = "-273.15", message = "Feels like temperature cannot be below absolute zero")
    @DecimalMax(value = "100.0", message = "Feels like temperature cannot exceed 100°C")
    @JsonProperty("feels_like")
    private Double feelsLike;
    
    @NotNull(message = "Minimum temperature is required")
    @DecimalMin(value = "-273.15", message = "Minimum temperature cannot be below absolute zero")
    @DecimalMax(value = "100.0", message = "Minimum temperature cannot exceed 100°C")
    @JsonProperty("min_temperature")
    private Double minTemperature;
    
    @NotNull(message = "Maximum temperature is required")
    @DecimalMin(value = "-273.15", message = "Maximum temperature cannot be below absolute zero")
    @DecimalMax(value = "100.0", message = "Maximum temperature cannot exceed 100°C")
    @JsonProperty("max_temperature")
    private Double maxTemperature;
    
    @NotNull(message = "Humidity is required")
    @Min(value = 0, message = "Humidity cannot be negative")
    @Max(value = 100, message = "Humidity cannot exceed 100%")
    private Integer humidity;
    
    @NotNull(message = "Wind speed is required")
    @DecimalMin(value = "0.0", message = "Wind speed cannot be negative")
    @DecimalMax(value = "500.0", message = "Wind speed cannot exceed 500 km/h")
    @JsonProperty("wind_speed")
    private Double windSpeed;
    
    @NotNull(message = "Wind direction is required")
    @Min(value = 0, message = "Wind direction must be between 0 and 360 degrees")
    @Max(value = 360, message = "Wind direction must be between 0 and 360 degrees")
    @JsonProperty("wind_direction")
    private Integer windDirection;
    
    @NotBlank(message = "Weather description cannot be blank")
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
    
    @NotNull(message = "Atmospheric pressure is required")
    @DecimalMin(value = "800.0", message = "Pressure must be at least 800 hPa")
    @DecimalMax(value = "1200.0", message = "Pressure cannot exceed 1200 hPa")
    private Double pressure;
    
    @DecimalMin(value = "0.0", message = "Visibility cannot be negative")
    @DecimalMax(value = "50.0", message = "Visibility cannot exceed 50 km")
    private Double visibility;
    
    @NotNull(message = "Timestamp is required")
    private Instant timestamp;
    
    @NotBlank(message = "Provider name cannot be blank")
    @Size(max = 100, message = "Provider name cannot exceed 100 characters")
    private String provider;
    
    // Default constructor
    public WeatherData() {
        this.timestamp = Instant.now();
    }
    
    // Constructor with required fields
    public WeatherData(String location, Double latitude, Double longitude, 
                      Double temperature, Double feelsLike, Double minTemperature, 
                      Double maxTemperature, Integer humidity, Double windSpeed, 
                      Integer windDirection, String description, Double pressure, 
                      String provider) {
        this();
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.temperature = temperature;
        this.feelsLike = feelsLike;
        this.minTemperature = minTemperature;
        this.maxTemperature = maxTemperature;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.windDirection = windDirection;
        this.description = description;
        this.pressure = pressure;
        this.provider = provider;
    }
    
    // Getters and Setters
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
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
    
    public Double getTemperature() {
        return temperature;
    }
    
    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }
    
    public Double getFeelsLike() {
        return feelsLike;
    }
    
    public void setFeelsLike(Double feelsLike) {
        this.feelsLike = feelsLike;
    }
    
    public Double getMinTemperature() {
        return minTemperature;
    }
    
    public void setMinTemperature(Double minTemperature) {
        this.minTemperature = minTemperature;
    }
    
    public Double getMaxTemperature() {
        return maxTemperature;
    }
    
    public void setMaxTemperature(Double maxTemperature) {
        this.maxTemperature = maxTemperature;
    }
    
    public Integer getHumidity() {
        return humidity;
    }
    
    public void setHumidity(Integer humidity) {
        this.humidity = humidity;
    }
    
    public Double getWindSpeed() {
        return windSpeed;
    }
    
    public void setWindSpeed(Double windSpeed) {
        this.windSpeed = windSpeed;
    }
    
    public Integer getWindDirection() {
        return windDirection;
    }
    
    public void setWindDirection(Integer windDirection) {
        this.windDirection = windDirection;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Double getPressure() {
        return pressure;
    }
    
    public void setPressure(Double pressure) {
        this.pressure = pressure;
    }
    
    public Double getVisibility() {
        return visibility;
    }
    
    public void setVisibility(Double visibility) {
        this.visibility = visibility;
    }
    
    public Instant getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getProvider() {
        return provider;
    }
    
    public void setProvider(String provider) {
        this.provider = provider;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WeatherData that = (WeatherData) o;
        return Objects.equals(location, that.location) &&
               Objects.equals(latitude, that.latitude) &&
               Objects.equals(longitude, that.longitude) &&
               Objects.equals(temperature, that.temperature) &&
               Objects.equals(feelsLike, that.feelsLike) &&
               Objects.equals(minTemperature, that.minTemperature) &&
               Objects.equals(maxTemperature, that.maxTemperature) &&
               Objects.equals(humidity, that.humidity) &&
               Objects.equals(windSpeed, that.windSpeed) &&
               Objects.equals(windDirection, that.windDirection) &&
               Objects.equals(description, that.description) &&
               Objects.equals(pressure, that.pressure) &&
               Objects.equals(visibility, that.visibility) &&
               Objects.equals(timestamp, that.timestamp) &&
               Objects.equals(provider, that.provider);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(location, latitude, longitude, temperature, feelsLike,
                          minTemperature, maxTemperature, humidity, windSpeed,
                          windDirection, description, pressure, visibility,
                          timestamp, provider);
    }
    
    @Override
    public String toString() {
        return "WeatherData{" +
               "location='" + location + '\'' +
               ", latitude=" + latitude +
               ", longitude=" + longitude +
               ", temperature=" + temperature +
               ", feelsLike=" + feelsLike +
               ", minTemperature=" + minTemperature +
               ", maxTemperature=" + maxTemperature +
               ", humidity=" + humidity +
               ", windSpeed=" + windSpeed +
               ", windDirection=" + windDirection +
               ", description='" + description + '\'' +
               ", pressure=" + pressure +
               ", visibility=" + visibility +
               ", timestamp=" + timestamp +
               ", provider='" + provider + '\'' +
               '}';
    }
}