package com.alumniconnect.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Allow static files & public pages
                .requestMatchers("/", "/index.html", "/student-login.html", "/alumni-login.html", "/forgot-password.html",
                                 "/alumni-register.html", "/student-register.html", "/mentor-request.html", 
                                 "/search-alumni.html", "/profile.html", "/student-dashboard.html", 
                                 "/alumni-dashboard.html", "/placement-posts.html", "/chat.html",
                                 "/feed.html", "/admin-login.html", "/admin-dashboard.html",
                                 "/css/**", "/js/**", "/uploads/**", "/favicon.ico").permitAll()
                // Allow Auth endpoints
                .requestMatchers("/students/login", "/students/register", "/students/reset-password",
                                 "/alumni/login", "/alumni/register", "/alumni/reset-password",
                                 "/admin/login").permitAll()
                // Allow WebSocket connection
                .requestMatchers("/ws-chat/**").permitAll()
                .anyRequest().authenticated()
            );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
