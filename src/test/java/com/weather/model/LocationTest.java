package com.weather.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Location Model Tests")
class LocationTest {
    
    private Validator validator;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }
    
    @Test
    @DisplayName("Should create Location with basic constructor")
    void shouldCreateLocationWithBasicConstructor() {
        Location location = new Location();
        assertNotNull(location);
    }
    
    @Test
    @DisplayName("Should validate coordinates correctly")
    void shouldValidateCoordinatesCorrectly() {
        Location location = new Location("Nairobi", -1.2921, 36.8219);
        assertTrue(location.isValidCoordinates());
        
        Location invalidLocation = new Location("Invalid", 95.0, 185.0);
        assertFalse(invalidLocation.isValidCoordinates());
    }
    
    @Test
    @DisplayName("Should fail validation when coordinates are out of range")
    void shouldFailValidationWhenCoordinatesOutOfRange() {
        Location location = new Location("Test", 95.0, 36.8219);
        Set<ConstraintViolation<Location>> violations = validator.validate(location);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Latitude must be between -90 and 90 degrees")));
        
        location.setLatitude(-1.2921);
        location.setLongitude(185.0);
        violations = validator.validate(location);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Longitude must be between -180 and 180 degrees")));
    }
    
    @Test
    @DisplayName("Should calculate distance between locations correctly")
    void shouldCalculateDistanceBetweenLocationsCorrectly() {
        Location nairobi = new Location("Nairobi", -1.2921, 36.8219);
        Location mombasa = new Location("Mombasa", -4.0435, 39.6682);
        
        double distance = nairobi.distanceTo(mombasa);
        
        // Distance between Nairobi and Mombasa is approximately 440-450 km
        assertTrue(distance > 400 && distance < 500, 
                  "Distance between Nairobi and Mombasa should be approximately 440-450 km, got: " + distance);
        
        // Distance to same location should be 0
        double sameLocationDistance = nairobi.distanceTo(nairobi);
        assertEquals(0.0, sameLocationDistance, 0.1, "Distance to same location should be 0");
    }
    
    @Test
    @DisplayName("Should validate Nairobi coordinates for map centering (Requirement 3.7)")
    void shouldValidateNairobiCoordinatesForMapCentering() {
        // Test Nairobi coordinates as specified in Requirement 3.7
        Location nairobi = new Location("Nairobi", -1.2921, 36.8219);
        
        assertTrue(nairobi.isValidCoordinates(), "Nairobi coordinates should be valid");
        assertEquals(-1.2921, nairobi.getLatitude());
        assertEquals(36.8219, nairobi.getLongitude());
        
        Set<ConstraintViolation<Location>> violations = validator.validate(nairobi);
        assertTrue(violations.isEmpty(), "Nairobi location should pass validation");
    }
    
    @Test
    @DisplayName("Should handle location search coordinates validation")
    void shouldHandleLocationSearchCoordinatesValidation() {
        // Test various location coordinates that might be searched
        Location london = new Location("London", 51.5074, -0.1278);
        Location tokyo = new Location("Tokyo", 35.6762, 139.6503);
        Location newYork = new Location("New York", 40.7128, -74.0060);
        
        assertTrue(london.isValidCoordinates(), "London coordinates should be valid");
        assertTrue(tokyo.isValidCoordinates(), "Tokyo coordinates should be valid");
        assertTrue(newYork.isValidCoordinates(), "New York coordinates should be valid");
        
        // Test validation passes for all locations
        Set<ConstraintViolation<Location>> londonViolations = validator.validate(london);
        Set<ConstraintViolation<Location>> tokyoViolations = validator.validate(tokyo);
        Set<ConstraintViolation<Location>> newYorkViolations = validator.validate(newYork);
        
        assertTrue(londonViolations.isEmpty(), "London location should pass validation");
        assertTrue(tokyoViolations.isEmpty(), "Tokyo location should pass validation");
        assertTrue(newYorkViolations.isEmpty(), "New York location should pass validation");
    }
    
    @Test
    @DisplayName("Should format address correctly for display")
    void shouldFormatAddressCorrectlyForDisplay() {
        Location fullLocation = new Location("Nairobi", "Kenya", "Nairobi County", -1.2921, 36.8219);
        assertEquals("Nairobi, Nairobi County, Kenya", fullLocation.getFormattedAddress());
        
        Location cityCountryLocation = new Location("London", "United Kingdom", null, 51.5074, -0.1278);
        assertEquals("London, United Kingdom", cityCountryLocation.getFormattedAddress());
        
        Location cityOnlyLocation = new Location("Tokyo", null, null, 35.6762, 139.6503);
        assertEquals("Tokyo", cityOnlyLocation.getFormattedAddress());
    }
}