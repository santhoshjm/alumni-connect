package com.alumniconnect.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS Configuration.
 *
 * This allows the HTML frontend (running from a file:// or localhost)
 * to call our Spring Boot REST APIs without getting "CORS blocked" errors.
 *
 * Since this is a college project with a simple HTML frontend,
 * we allow all origins for easy development.
 */
@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")           // Allow all API endpoints
                        .allowedOrigins("*")          // Allow frontend from any origin
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*");
            }
        };
    }

}
