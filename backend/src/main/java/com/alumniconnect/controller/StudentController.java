package com.alumniconnect.controller;

import com.alumniconnect.dto.AuthResponse;
import com.alumniconnect.dto.LoginRequest;
import com.alumniconnect.dto.StudentRequest;
import com.alumniconnect.entity.Student;
import com.alumniconnect.security.JwtTokenProvider;
import com.alumniconnect.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Student APIs.
 */
@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public StudentController(StudentService studentService,
                             AuthenticationManager authenticationManager,
                             JwtTokenProvider tokenProvider) {
        this.studentService = studentService;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/register")
    public ResponseEntity<Student> register(@RequestBody StudentRequest request) {
        Student student = studentService.register(request);
        return new ResponseEntity<>(student, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenProvider.generateToken(authentication);

        Student student = studentService.login(request); // validation and return details

        AuthResponse authResponse = new AuthResponse(
                token,
                "STUDENT",
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getYear(),
                student.getDepartment(),
                "APPROVED" // Students are approved automatically
        );

        return ResponseEntity.ok(authResponse);
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        List<Student> students = studentService.getAllStudents();
        return ResponseEntity.ok(students);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        Student student = studentService.getStudentById(id);
        return ResponseEntity.ok(student);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id,
                                                 @RequestBody StudentRequest request) {
        Student updated = studentService.updateStudent(id, request);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<java.util.Map<String, String>> resetPassword(@RequestBody com.alumniconnect.dto.ResetPasswordRequest request) {
        studentService.resetPassword(request);
        java.util.Map<String, String> response = new java.util.HashMap<>();
        response.put("message", "Password reset successful.");
        return ResponseEntity.ok(response);
    }
}
