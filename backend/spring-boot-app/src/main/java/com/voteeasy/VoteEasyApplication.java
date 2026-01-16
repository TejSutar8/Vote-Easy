package com.voteeasy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Vote-Easy Application - Main Entry Point
 * 
 * This is the main class that bootstraps the Spring Boot application.
 * It enables auto-configuration, component scanning, and configuration.
 * 
 * @author Vote-Easy Team
 * @version 1.0.0
 */
@SpringBootApplication
public class VoteEasyApplication {

    /**
     * Main method - Application entry point
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(VoteEasyApplication.class, args);
        System.out.println("""
            
            ==============================================
               Vote-Easy Backend API Started Successfully
               Server running at: http://localhost:8080/api
            ==============================================
            """
        );
    }

    /**
     * CORS Configuration Bean
     * 
     * Configures Cross-Origin Resource Sharing to allow frontend
     * running on different port/domain to access the API.
     * 
     * @return WebMvcConfigurer with CORS settings
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("*")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(false)
                        .maxAge(3600);
            }
        };
    }
}
