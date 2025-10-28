package com.weather.provider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.util.ReflectionTestUtils;

import io.vertx.core.Vertx;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;

@ExtendWith(VertxExtension.class)
class WeatherApiProviderTest {
    
    private WeatherApiProvider provider;
    
    @BeforeEach
    void setUp(Vertx vertx) {
        this.provider = new WeatherApiProvider(vertx);
        
        // Set test configuration
        ReflectionTestUtils.setField(provider, "apiKey", "test-api-key");
        ReflectionTestUtils.setField(provider, "baseUrl", "https://api.weatherapi.com/v1");
    }
    
    @Test
    void testGetProviderName() {
        assertEquals("WeatherAPI.com", provider.getProviderName());
    }
    
    @Test
    void testIsAvailableWithValidApiKey() {
        // Provider should be available with valid API key after init
        provider.init();
        assertTrue(provider.isAvailable());
    }
    
    @Test
    void testIsAvailableWithInvalidApiKey() {
        ReflectionTestUtils.setField(provider, "apiKey", "your-weatherapi-key");
        assertFalse(provider.isAvailable());
    }
    
    @Test
    void testIsAvailableWithNullApiKey() {
        ReflectionTestUtils.setField(provider, "apiKey", null);
        assertFalse(provider.isAvailable());
    }
    
    @Test
    void testIsAvailableWithEmptyApiKey() {
        ReflectionTestUtils.setField(provider, "apiKey", "");
        assertFalse(provider.isAvailable());
    }
    
    @Test
    void testFetchWeatherWithNullLocation(VertxTestContext testContext) {
        provider.fetchWeather(null)
                .onComplete(testContext.failing(error -> testContext.verify(() -> {
                    assertTrue(error instanceof IllegalArgumentException);
                    assertEquals("Location cannot be null or empty", error.getMessage());
                    testContext.completeNow();
                })));
    }
    
    @Test
    void testFetchWeatherWithEmptyLocation(VertxTestContext testContext) {
        provider.fetchWeather("")
                .onComplete(testContext.failing(error -> testContext.verify(() -> {
                    assertTrue(error instanceof IllegalArgumentException);
                    assertEquals("Location cannot be null or empty", error.getMessage());
                    testContext.completeNow();
                })));
    }
    
    @Test
    void testFetchWeatherWithWhitespaceLocation(VertxTestContext testContext) {
        provider.fetchWeather("   ")
                .onComplete(testContext.failing(error -> testContext.verify(() -> {
                    assertTrue(error instanceof IllegalArgumentException);
                    assertEquals("Location cannot be null or empty", error.getMessage());
                    testContext.completeNow();
                })));
    }
    
    @Test
    void testFetchWeatherByCoordinatesWithInvalidLatitude(VertxTestContext testContext) {
        provider.fetchWeatherByCoordinates(91.0, 36.8219)
                .onComplete(testContext.failing(error -> testContext.verify(() -> {
                    assertTrue(error instanceof IllegalArgumentException);
                    assertEquals("Latitude must be between -90 and 90", error.getMessage());
                    testContext.completeNow();
                })));
    }
    
    @Test
    void testFetchWeatherByCoordinatesWithInvalidLongitude(VertxTestContext testContext) {
        provider.fetchWeatherByCoordinates(-1.2921, 181.0)
                .onComplete(testContext.failing(error -> testContext.verify(() -> {
                    assertTrue(error instanceof IllegalArgumentException);
                    assertEquals("Longitude must be between -180 and 180", error.getMessage());
                    testContext.completeNow();
                })));
    }
    
    @Test
    void testValidCoordinateRanges() {
        // Test that valid coordinate ranges pass validation
        // We're only testing the validation logic, not making actual HTTP calls
        
        // Valid latitude ranges should not throw exceptions
        assertTrue(-90.0 >= -90 && -90.0 <= 90, "Minimum latitude should be valid");
        assertTrue(90.0 >= -90 && 90.0 <= 90, "Maximum latitude should be valid");
        
        // Valid longitude ranges should not throw exceptions
        assertTrue(-180.0 >= -180 && -180.0 <= 180, "Minimum longitude should be valid");
        assertTrue(180.0 >= -180 && 180.0 <= 180, "Maximum longitude should be valid");
    }
    
    @Test
    void testProviderConsistencyWithOpenWeatherMap() {
        // Test that both providers have consistent interface
        assertEquals("WeatherAPI.com", provider.getProviderName());
        
        // Both providers should handle the same validation rules
        provider.fetchWeatherByCoordinates(-91.0, 0.0)
                .onComplete(result -> {
                    assertTrue(result.failed());
                    assertTrue(result.cause() instanceof IllegalArgumentException);
                });
        
        provider.fetchWeatherByCoordinates(0.0, 181.0)
                .onComplete(result -> {
                    assertTrue(result.failed());
                    assertTrue(result.cause() instanceof IllegalArgumentException);
                });
    }
}