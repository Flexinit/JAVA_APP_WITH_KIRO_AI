package com.weather;

import io.vertx.core.Vertx;
import io.vertx.core.VertxOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Spring Boot application class with Vert.x integration
 * Follows reactive programming principles with functional approach
 */
@SpringBootApplication
@EnableScheduling
public class ReactiveWeatherApiApplication {

    @Value("${vertx.worker-pool-size:20}")
    private int workerPoolSize;

    @Value("${vertx.event-loop-pool-size:4}")
    private int eventLoopPoolSize;

    public static void main(String[] args) {
        SpringApplication.run(ReactiveWeatherApiApplication.class, args);
    }

    /**
     * Creates Vert.x instance as Spring Bean for dependency injection
     * Configured for optimal reactive performance
     */
    @Bean
    public Vertx vertx() {
        VertxOptions options = new VertxOptions()
                .setWorkerPoolSize(workerPoolSize)
                .setEventLoopPoolSize(eventLoopPoolSize);
        
        return Vertx.vertx(options);
    }
}