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
 * OpenWeatherMap API provider implementation for fetching weather data.
 * Uses reactive HTTP client with proper error handling and data transformation.
 */
@Component
public class OpenWeatherMapProvider implements WeatherProvider {
    
    private static final Logger logger = LoggerFactory.getLogger(OpenWeatherMapProvider.class);
    
    private final Vertx vertx;
    private WebClient webClient;
    
    @Value("${weather.openweather.api-key}")
    private String apiKey;
    
    @Value("${weather.openweather.base-url}")
    private String baseUrl;
    
    public OpenWeatherMapProvider(Vertx vertx) {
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
        logger.info("OpenWeatherMap provider initialized");
    }
    
    @Override
    public Future<WeatherData> fetchWeather(String location) {
        Promise<WeatherData> promise = Promise.promise();
        
        if (location == null || location.trim().isEmpty()) {
            promise.fail(new IllegalArgumentException("Location cannot be null or empty"));
            return promise.future();
        }
        
        String url = baseUrl + "/weather";
        
        webClient.getAbs(url)
                .addQueryParam("q", location.trim())
                .addQueryParam("appid", apiKey)
                .addQueryParam("units", "metric")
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
                        String errorMsg = String.format("OpenWeatherMap API error: %d - %s", 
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
        
        String url = baseUrl + "/weather";
        
        webClient.getAbs(url)
                .addQueryParam("lat", String.valueOf(latitude))
                .addQueryParam("lon", String.valueOf(longitude))
                .addQueryParam("appid", apiKey)
                .addQueryParam("units", "metric")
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
                        String errorMsg = String.format("OpenWeatherMap API error: %d - %s", 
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
        return "OpenWeatherMap";
    }
    
    @Override
    public boolean isAvailable() {
        return apiKey != null && !apiKey.trim().isEmpty() && 
               !apiKey.equals("your-openweather-api-key") && webClient != null;
    }
    
    /**
     * Parses OpenWeatherMap API response into WeatherData object.
     * 
     * @param json the JSON response from OpenWeatherMap API
     * @return WeatherData object with parsed information
     */
    private WeatherData parseWeatherResponse(JsonObject json) {
        WeatherData weatherData = new WeatherData();
        
        // Location information
        weatherData.setLocation(json.getString("name"));
        JsonObject coord = json.getJsonObject("coord");
        if (coord != null) {
            weatherData.setLatitude(coord.getDouble("lat"));
            weatherData.setLongitude(coord.getDouble("lon"));
        }
        
        // Temperature information
        JsonObject main = json.getJsonObject("main");
        if (main != null) {
            weatherData.setTemperature(main.getDouble("temp"));
            weatherData.setFeelsLike(main.getDouble("feels_like"));
            weatherData.setMinTemperature(main.getDouble("temp_min"));
            weatherData.setMaxTemperature(main.getDouble("temp_max"));
            weatherData.setHumidity(main.getInteger("humidity"));
            weatherData.setPressure(main.getDouble("pressure"));
        }
        
        // Wind information
        JsonObject wind = json.getJsonObject("wind");
        if (wind != null) {
            weatherData.setWindSpeed(wind.getDouble("speed"));
            weatherData.setWindDirection(wind.getInteger("deg", 0));
        }
        
        // Weather description
        JsonObject weather = json.getJsonArray("weather").getJsonObject(0);
        if (weather != null) {
            weatherData.setDescription(weather.getString("description"));
        }
        
        // Visibility
        if (json.containsKey("visibility")) {
            weatherData.setVisibility(json.getDouble("visibility") / 1000.0); // Convert to km
        }
        
        // Metadata
        weatherData.setTimestamp(Instant.now());
        weatherData.setProvider(getProviderName());
        
        return weatherData;
    }
}