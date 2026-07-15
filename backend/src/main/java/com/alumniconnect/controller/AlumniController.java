package com.alumniconnect.controller;

import com.alumniconnect.dto.AlumniRequest;
import com.alumniconnect.dto.AuthResponse;
import com.alumniconnect.dto.LoginRequest;
import com.alumniconnect.entity.Alumni;
import com.alumniconnect.security.JwtTokenProvider;
import com.alumniconnect.service.AlumniService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Alumni APIs.
 */
@RestController
@RequestMapping("/alumni")
public class AlumniController {

    private final AlumniService alumniService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public AlumniController(AlumniService alumniService,
                            AuthenticationManager authenticationManager,
                            JwtTokenProvider tokenProvider) {
        this.alumniService = alumniService;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/register")
    public ResponseEntity<Alumni> register(@RequestBody AlumniRequest request) {
        Alumni alumni = alumniService.register(request);
        return new ResponseEntity<>(alumni, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        // Authenticate credentials via Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(authentication);

        Alumni alumni = alumniService.login(request);

        AuthResponse authResponse = new AuthResponse(
                token,
                "ALUMNI",
                alumni.getId(),
                alumni.getName(),
                alumni.getEmail(),
                alumni.getCompany(),
                alumni.getDepartment(),
                alumni.getStatus()
        );

        return ResponseEntity.ok(authResponse);
    }

    @GetMapping
    public ResponseEntity<List<Alumni>> getAllAlumni(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sortBy) {
        
        List<Alumni> alumniList = alumniService.searchAlumni(keyword, sortBy);
        return ResponseEntity.ok(alumniList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Alumni> getAlumniById(@PathVariable Long id) {
        Alumni alumni = alumniService.getAlumniById(id);
        return ResponseEntity.ok(alumni);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Alumni> updateAlumni(@PathVariable Long id,
                                               @RequestBody AlumniRequest request) {
        Alumni updated = alumniService.updateAlumni(id, request);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<java.util.Map<String, String>> resetPassword(@RequestBody com.alumniconnect.dto.ResetPasswordRequest request) {
        alumniService.resetPassword(request);
        java.util.Map<String, String> response = new java.util.HashMap<>();
        response.put("message", "Password reset successful.");
        return ResponseEntity.ok(response);
    }
}
