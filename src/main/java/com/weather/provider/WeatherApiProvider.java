package com.weather.provider;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.weather.model.WeatherData;

import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;
import io.vertx.ext.web.client.WebClientOptions;
import jakarta.annotation.PostConstruct;

/**
 * WeatherAPI.com provider implementation as backup weather data source.
 * Ensures consistent data format with primary provider.
 */
@Component
public class WeatherApiProvider implements WeatherProvider {
    
    private static final Logger logger = LoggerFactory.getLogger(WeatherApiProvider.class);
    
    private final Vertx vertx;
    private WebClient webClient;
    
    @Value("${weather.weatherapi.api-key}")
    private String apiKey;
    
    @Value("${weather.weatherapi.base-url}")
    private String baseUrl;
    
    public WeatherApiProvider(Vertx vertx) {
        this.vertx = vertx;
    }
    
    @PostConstruct
    public void init() {
        WebClientOptions options = new WebClientOptions()
                .setConnectTimeout(5000)
                .setIdleTimeout(10000)
                .setSsl(true)
                .setTrustAll(true);
        
        this.webClient = WebClient.create(vertx, options);
        logger.info("WeatherAPI.com provider initialized");
    }
    
    @Override
    public Future<WeatherData> fetchWeather(String location) {
        Promise<WeatherData> promise = Promise.promise();
        
        if (location == null || location.trim().isEmpty()) {
            promise.fail(new IllegalArgumentException("Location cannot be null or empty"));
            return promise.future();
        }
        
        String url = baseUrl + "/current.json";
        
        webClient.getAbs(url)
                .addQueryParam("key", apiKey)
                .addQueryParam("q", location.trim())
                .addQueryParam("aqi", "no")
                .send()
                .onSuccess(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            JsonObject json = response.bodyAsJsonObject();
                            WeatherData weatherData = parseWeatherResponse(json);
                            logger.debug("Successfully fetched weather for location: {}", location);
                            promise.complete(weatherData);
                        } catch (Exception e) {
                            logger.error("Error parsing weather response for location: {}", location, e);
                            promise.fail(new RuntimeException("Failed to parse weather data", e));
                        }
                    } else {
                        String errorMsg = String.format("WeatherAPI.com error: %d - %s", 
                                response.statusCode(), response.bodyAsString());
                        logger.error(errorMsg);
                        promise.fail(new RuntimeException(errorMsg));
                    }
                })
                .onFailure(error -> {
                    logger.error("Failed to fetch weather for location: {}", location, error);
                    promise.fail(new RuntimeException("Network error while fetching weather data", error));
                });
        
        return promise.future();
    }
    
    @Override
    public Future<WeatherData> fetchWeatherByCoordinates(double latitude, double longitude) {
        Promise<WeatherData> promise = Promise.promise();
        
        if (latitude < -90 || latitude > 90) {
            promise.fail(new IllegalArgumentException("Latitude must be between -90 and 90"));
            return promise.future();
        }
        
        if (longitude < -180 || longitude > 180) {
            promise.fail(new IllegalArgumentException("Longitude must be between -180 and 180"));
            return promise.future();
        }
        
        String url = baseUrl + "/current.json";
        String coordinates = latitude + "," + longitude;
        
        webClient.getAbs(url)
                .addQueryParam("key", apiKey)
                .addQueryParam("q", coordinates)
                .addQueryParam("aqi", "no")
                .send()
                .onSuccess(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            JsonObject json = response.bodyAsJsonObject();
                            WeatherData weatherData = parseWeatherResponse(json);
                            logger.debug("Successfully fetched weather for coordinates: {}, {}", latitude, longitude);
                            promise.complete(weatherData);
                        } catch (Exception e) {
                            logger.error("Error parsing weather response for coordinates: {}, {}", latitude, longitude, e);
                            promise.fail(new RuntimeException("Failed to parse weather data", e));
                        }
                    } else {
                        String errorMsg = String.format("WeatherAPI.com error: %d - %s", 
                                response.statusCode(), response.bodyAsString());
                        logger.error(errorMsg);
                        promise.fail(new RuntimeException(errorMsg));
                    }
                })
                .onFailure(error -> {
                    logger.error("Failed to fetch weather for coordinates: {}, {}", latitude, longitude, error);
                    promise.fail(new RuntimeException("Network error while fetching weather data", error));
                });
        
        return promise.future();
    }
    
    @Override
    public String getProviderName() {
        return "WeatherAPI.com";
    }
    
    @Override
    public boolean isAvailable() {
        return apiKey != null && !apiKey.trim().isEmpty() && 
               !apiKey.equals("your-weatherapi-key") && webClient != null;
    }
    
    /**
     * Parses WeatherAPI.com response into WeatherData object.
     * Ensures consistent format with OpenWeatherMap provider.
     * 
     * @param json the JSON response from WeatherAPI.com
     * @return WeatherData object with parsed information
     */
    private WeatherData parseWeatherResponse(JsonObject json) {
        WeatherData weatherData = new WeatherData();
        
        // Location information
        JsonObject location = json.getJsonObject("location");
        if (location != null) {
            weatherData.setLocation(location.getString("name"));
            weatherData.setLatitude(location.getDouble("lat"));
            weatherData.setLongitude(location.getDouble("lon"));
        }
        
        // Current weather information
        JsonObject current = json.getJsonObject("current");
        if (current != null) {
            // Temperature information
            weatherData.setTemperature(current.getDouble("temp_c"));
            weatherData.setFeelsLike(current.getDouble("feelslike_c"));
            
            // WeatherAPI.com doesn't provide min/max in current endpoint
            // Set them to current temperature as fallback
            weatherData.setMinTemperature(current.getDouble("temp_c"));
            weatherData.setMaxTemperature(current.getDouble("temp_c"));
            
            weatherData.setHumidity(current.getInteger("humidity"));
            weatherData.setPressure(current.getDouble("pressure_mb"));
            
            // Wind information
            weatherData.setWindSpeed(current.getDouble("wind_kph") / 3.6); // Convert kph to m/s
            weatherData.setWindDirection(current.getInteger("wind_degree"));
            
            // Weather description
            JsonObject condition = current.getJsonObject("condition");
            if (condition != null) {
                weatherData.setDescription(condition.getString("text").toLowerCase());
            }
            
            // Visibility
            weatherData.setVisibility(current.getDouble("vis_km"));
        }
        
        // Metadata
        weatherData.setTimestamp(Instant.now());
        weatherData.setProvider(getProviderName());
        
        return weatherData;
    }
}