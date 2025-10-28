# Weather API Design Document

## Overview

A reactive weather reading system built with Java Spring Boot and Vert.x that provides real-time weather updates through a dynamic web interface with Google Maps integration. The system will use OpenWeatherMap API as the primary weather data provider with WeatherAPI.com as backup.

## Architecture

### System Architecture
```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────────┐
│   Web Browser   │◄──►│  Spring Boot +   │◄──►│ External Weather    │
│  (HTML/JS/CSS)  │    │     Vert.x       │    │ APIs (OpenWeather)  │
│                 │    │   Application    │    │                     │
└─────────────────┘    └──────────────────┘    └─────────────────────┘
        │                        │
        │                        │
        ▼                        ▼
┌─────────────────┐    ┌──────────────────┐
│  Google Maps    │    │   WebSocket      │
│     API         │    │  Connection      │
└─────────────────┘    └──────────────────┘
```

### Technology Stack
- **Backend**: Java Spring Boot with Eclipse Vert.x
- **Frontend**: HTML5, CSS3, JavaScript (ES6+)
- **Real-time Communication**: WebSockets with Vert.x Event Bus
- **Weather APIs**: 
  - Primary: OpenWeatherMap API (free tier, good coverage)
  - Backup: WeatherAPI.com
- **Maps**: Google Maps JavaScript API
- **Build Tool**: Maven
- **Testing**: JUnit 5, Vert.x Unit, Mockito

## Components and Interfaces

### Backend Components

#### 1. Weather Service Layer
```java
@Service
public class ReactiveWeatherService {
    Future<WeatherData> getCurrentWeather(String location);
    Future<WeatherData> getWeatherByCoordinates(double lat, double lon);
    Flux<WeatherData> getWeatherStream(String location);
}
```

#### 2. Weather Provider Interface
```java
public interface WeatherProvider {
    Future<WeatherData> fetchWeather(String location);
    Future<WeatherData> fetchWeatherByCoordinates(double lat, double lon);
    String getProviderName();
    boolean isAvailable();
}
```

#### 3. WebSocket Handler
```java
@Component
public class WeatherWebSocketHandler {
    void handleConnection(ServerWebSocket webSocket);
    void broadcastWeatherUpdate(WeatherData data);
    void subscribeToLocation(String location, String sessionId);
}
```

#### 4. Weather Controller
```java
@RestController
@RequestMapping("/api/weather")
public class WeatherController {
    @GetMapping("/current/{location}")
    Future<ResponseEntity<WeatherData>> getCurrentWeather(@PathVariable String location);
    
    @GetMapping("/coordinates")
    Future<ResponseEntity<WeatherData>> getWeatherByCoordinates(
        @RequestParam double lat, @RequestParam double lon);
}
```

### Frontend Components

#### 1. Weather Dashboard (HTML)
- Location search input
- Weather information display panel
- Google Maps container
- Real-time update indicators

#### 2. JavaScript Modules
- `WeatherClient`: Handles API calls and WebSocket connections
- `MapManager`: Manages Google Maps integration
- `UIController`: Updates DOM elements with weather data
- `LocationService`: Handles geolocation and location search

## Data Models

### WeatherData Model
```java
public class WeatherData {
    private String location;
    private double latitude;
    private double longitude;
    private double temperature;
    private double feelsLike;
    private double minTemperature;
    private double maxTemperature;
    private int humidity;
    private double windSpeed;
    private int windDirection;
    private String description;
    private double pressure;
    private double visibility;
    private long timestamp;
    private String provider;
}
```

### Location Model
```java
public class Location {
    private String name;
    private String country;
    private String state;
    private double latitude;
    private double longitude;
}
```

## Error Handling

### Backend Error Handling
- **Provider Failover**: Automatic switching between weather providers
- **Circuit Breaker**: Prevent cascading failures with external APIs
- **Retry Logic**: Exponential backoff for transient failures
- **Validation**: Input validation for coordinates and location names
- **Rate Limiting**: Respect API rate limits with request queuing

### Frontend Error Handling
- **Connection Loss**: Automatic WebSocket reconnection
- **API Errors**: User-friendly error messages
- **Geolocation Errors**: Fallback to default location (Nairobi)
- **Map Loading Errors**: Graceful degradation without maps

## Real-time Updates Implementation

### WebSocket Flow
1. Client connects to WebSocket endpoint
2. Client subscribes to weather updates for specific location
3. Server schedules periodic weather data fetching (5-minute intervals)
4. Server pushes updates to subscribed clients
5. Client updates UI with new weather data

### Event Bus Integration
```java
// Server-side event publishing
vertx.eventBus().publish("weather.update", weatherData);

// Client subscription handling
vertx.eventBus().consumer("weather.update", message -> {
    broadcastToWebSocketClients(message.body());
});
```

## Testing Strategy

### Unit Tests (100% Coverage)
- Weather service business logic
- Provider failover mechanisms
- Data transformation and validation
- WebSocket message handling

### Integration Tests
- External API integration with mock responses
- WebSocket connection and message flow
- End-to-end weather data retrieval
- Map integration functionality

### Test Data
- Mock weather responses for different locations
- Test coordinates for Nairobi and other cities
- Error scenarios for provider failures

## Security Considerations

- **API Key Management**: Store weather API keys in environment variables
- **Input Validation**: Sanitize location inputs to prevent injection
- **Rate Limiting**: Implement client-side rate limiting
- **CORS Configuration**: Proper CORS setup for frontend-backend communication

## Performance Optimization

- **Caching**: Cache weather data for 5 minutes to reduce API calls
- **Connection Pooling**: Efficient HTTP client configuration
- **Lazy Loading**: Load Google Maps API only when needed
- **Compression**: Enable response compression for API endpoints

## Configuration

### Application Properties
```properties
# Weather API Configuration
weather.openweather.api-key=${OPENWEATHER_API_KEY}
weather.weatherapi.api-key=${WEATHERAPI_API_KEY}
weather.cache.ttl=300000
weather.update.interval=300000

# Google Maps Configuration
google.maps.api-key=${GOOGLE_MAPS_API_KEY}

# Default Location (Nairobi)
app.default.latitude=-1.2921
app.default.longitude=36.8219
app.default.location=Nairobi,Kenya
```