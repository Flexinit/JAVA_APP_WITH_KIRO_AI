package com.weather.provider;

import com.weather.model.WeatherData;

import io.vertx.core.Future;

/**
 * Interface for weather data providers that fetch weather information from external APIs.
 * Supports both location-based and coordinate-based weather queries with reactive programming.
 */
public interface WeatherProvider {
    
    /**
     * Fetches current weather data for a given location name.
     * 
     * @param location the location name (e.g., "Nairobi", "London,UK")
     * @return Future containing WeatherData or failure if unable to fetch
     */
    Future<WeatherData> fetchWeather(String location);
    
    /**
     * Fetches current weather data for specific coordinates.
     * 
     * @param latitude the latitude coordinate (-90 to 90)
     * @param longitude the longitude coordinate (-180 to 180)
     * @return Future containing WeatherData or failure if unable to fetch
     */
    Future<WeatherData> fetchWeatherByCoordinates(double latitude, double longitude);
    
    /**
     * Returns the name of this weather provider.
     * 
     * @return provider name for identification and logging
     */
    String getProviderName();
    
    /**
     * Checks if this weather provider is currently available.
     * Can be used for health checks and provider selection.
     * 
     * @return true if provider is available, false otherwise
     */
    boolean isAvailable();
}