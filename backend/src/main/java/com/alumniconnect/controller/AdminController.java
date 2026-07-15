package com.alumniconnect.controller;

import com.alumniconnect.dto.AuthResponse;
import com.alumniconnect.dto.LoginRequest;
import com.alumniconnect.entity.Alumni;
import com.alumniconnect.entity.Event;
import com.alumniconnect.security.JwtTokenProvider;
import com.alumniconnect.service.AdminService;
import com.alumniconnect.service.EventService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final EventService eventService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public AdminController(AdminService adminService,
                           EventService eventService,
                           AuthenticationManager authenticationManager,
                           JwtTokenProvider tokenProvider) {
        this.adminService = adminService;
        this.eventService = eventService;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(authentication);

        AuthResponse authResponse = new AuthResponse(
                token,
                "ADMIN",
                1L, // Default Admin ID
                "Administrator",
                request.getEmail(),
                "N/A",
                "IT",
                "APPROVED"
        );

        return ResponseEntity.ok(authResponse);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(adminService.getStats());
    }

    @PutMapping("/verify/{id}")
    public ResponseEntity<Alumni> verifyAlumni(@PathVariable Long id, @RequestParam String status) {
        Alumni verified = adminService.verifyAlumni(id, status);
        return ResponseEntity.ok(verified);
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<Map<String, String>> deleteStudent(@PathVariable Long id) {
        adminService.deleteStudent(id);
        return ResponseEntity.ok(Map.of("message", "Student deleted successfully."));
    }

    @DeleteMapping("/alumni/{id}")
    public ResponseEntity<Map<String, String>> deleteAlumni(@PathVariable Long id) {
        adminService.deleteAlumni(id);
        return ResponseEntity.ok(Map.of("message", "Alumni deleted successfully."));
    }

    @PostMapping("/events")
    public ResponseEntity<Event> createEvent(@RequestBody Event event) {
        Event created = eventService.createEvent(
                event.getTitle(),
                event.getDescription(),
                event.getEventType(),
                event.getDate(),
                event.getLocation()
        );
        return ResponseEntity.ok(created);
    }
}
