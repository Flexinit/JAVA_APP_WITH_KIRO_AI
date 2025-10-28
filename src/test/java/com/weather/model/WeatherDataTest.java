package com.weather.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.time.Instant;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("WeatherData Model Tests")
class WeatherDataTest {
    
    private Validator validator;
    private WeatherData validWeatherData;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        
        // Create valid weather data for testing
        validWeatherData = new WeatherData(
            "Nairobi, Kenya",
            -1.2921,
            36.8219,
            23.5,
            25.2,
            18.0,
            28.0,
            65,
            12.5,
            180,
            "Partly cloudy",
            1013.25,
            "OpenWeatherMap"
        );
        validWeatherData.setVisibility(10.0);
    }
    
    @Test
    @DisplayName("Should create valid WeatherData with all required fields")
    void shouldCreateValidWeatherData() {
        Set<ConstraintViolation<WeatherData>> violations = validator.validate(validWeatherData);
        assertTrue(violations.isEmpty(), "Valid weather data should have no validation violations");
        
        assertEquals("Nairobi, Kenya", validWeatherData.getLocation());
        assertEquals(-1.2921, validWeatherData.getLatitude());
        assertEquals(36.8219, validWeatherData.getLongitude());
        assertEquals(23.5, validWeatherData.getTemperature());
        assertEquals(25.2, validWeatherData.getFeelsLike());
        assertEquals(18.0, validWeatherData.getMinTemperature());
        assertEquals(28.0, validWeatherData.getMaxTemperature());
        assertEquals(65, validWeatherData.getHumidity());
        assertEquals(12.5, validWeatherData.getWindSpeed());
        assertEquals(180, validWeatherData.getWindDirection());
        assertEquals("Partly cloudy", validWeatherData.getDescription());
        assertEquals(1013.25, validWeatherData.getPressure());
        assertEquals(10.0, validWeatherData.getVisibility());
        assertEquals("OpenWeatherMap", validWeatherData.getProvider());
        assertNotNull(validWeatherData.getTimestamp());
    }
    
    @Test
    @DisplayName("Should automatically set timestamp on creation")
    void shouldSetTimestampAutomatically() {
        WeatherData weatherData = new WeatherData();
        assertNotNull(weatherData.getTimestamp());
        assertTrue(weatherData.getTimestamp().isBefore(Instant.now().plusSeconds(1)));
    }
    
    @Test
    @DisplayName("Should fail validation when location is blank")
    void shouldFailValidationWhenLocationIsBlank() {
        validWeatherData.setLocation("");
        Set<ConstraintViolation<WeatherData>> violations = validator.validate(validWeatherData);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Location cannot be blank")));
    }
    
    @Test
    @DisplayName("Should fail validation when latitude is out of range")
    void shouldFailValidationWhenLatitudeOutOfRange() {
        validWeatherData.setLatitude(95.0);
        Set<ConstraintViolation<WeatherData>> violations = validator.validate(validWeatherData);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Latitude must be between -90 and 90 degrees")));
        
        validWeatherData.setLatitude(-95.0);
        violations = validator.validate(validWeatherData);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Latitude must be between -90 and 90 degrees")));
    }
    
    @Test
    @DisplayName("Should fail validation when temperature is below absolute zero")
    void shouldFailValidationWhenTemperatureBelowAbsoluteZero() {
        validWeatherData.setTemperature(-300.0);
        Set<ConstraintViolation<WeatherData>> violations = validator.validate(validWeatherData);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Temperature cannot be below absolute zero")));
    }
    
    @Test
    @DisplayName("Should fail validation when humidity is out of range")
    void shouldFailValidationWhenHumidityOutOfRange() {
        validWeatherData.setHumidity(-5);
        Set<ConstraintViolation<WeatherData>> violations = validator.validate(validWeatherData);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Humidity cannot be negative")));
        
        validWeatherData.setHumidity(105);
        violations = validator.validate(validWeatherData);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Humidity cannot exceed 100%")));
    }
    
    @Test
    @DisplayName("Should support decimal precision for temperature values (Requirement 1.2)")
    void shouldSupportDecimalPrecisionForTemperature() {
        // Test decimal precision for temperature (Requirement 1.2)
        validWeatherData.setTemperature(23.7);
        validWeatherData.setFeelsLike(25.3);
        validWeatherData.setMinTemperature(18.2);
        validWeatherData.setMaxTemperature(28.9);
        
        Set<ConstraintViolation<WeatherData>> violations = validator.validate(validWeatherData);
        assertTrue(violations.isEmpty(), "Decimal temperature values should be valid");
        
        assertEquals(23.7, validWeatherData.getTemperature());
        assertEquals(25.3, validWeatherData.getFeelsLike());
        assertEquals(18.2, validWeatherData.getMinTemperature());
        assertEquals(28.9, validWeatherData.getMaxTemperature());
    }
    
    @Test
    @DisplayName("Should fail validation when longitude is out of range")
    void shouldFailValidationWhenLongitudeOutOfRange() {
        validWeatherData.setLongitude(185.0);
        Set<ConstraintViolation<WeatherData>> violations = validator.validate(validWeatherData);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Longitude must be between -180 and 180 degrees")));
        
        validWeatherData.setLongitude(-185.0);
        violations = validator.validate(validWeatherData);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Longitude must be between -180 and 180 degrees")));
    }
    
    @Test
    @DisplayName("Should fail validation when wind direction is out of range")
    void shouldFailValidationWhenWindDirectionOutOfRange() {
        validWeatherData.setWindDirection(-1);
        Set<ConstraintViolation<WeatherData>> violations = validator.validate(validWeatherData);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Wind direction must be between 0 and 360 degrees")));
        
        validWeatherData.setWindDirection(361);
        violations = validator.validate(validWeatherData);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Wind direction must be between 0 and 360 degrees")));
    }
}