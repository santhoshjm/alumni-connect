package com.alumniconnect.service;

import com.alumniconnect.dto.LoginRequest;
import com.alumniconnect.dto.StudentRequest;
import com.alumniconnect.entity.Student;
import com.alumniconnect.exception.DuplicateResourceException;
import com.alumniconnect.exception.InvalidCredentialsException;
import com.alumniconnect.exception.ResourceNotFoundException;
import com.alumniconnect.repository.StudentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service layer for Student operations.
 */
@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Student register(StudentRequest request) {
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        Student student = new Student();
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setPassword(passwordEncoder.encode(request.getPassword())); // BCrypt encryption
        student.setDepartment(request.getDepartment());
        student.setYear(request.getYear());
        student.setPhone(request.getPhone());
        student.setAvatar(request.getAvatar() != null ? request.getAvatar() : "");
        student.setSkills(request.getSkills() != null ? request.getSkills() : "");
        student.setAbout(request.getAbout() != null ? request.getAbout() : "");

        return studentRepository.save(student);
    }

    public Student login(LoginRequest request) {
        Student student = studentRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), student.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        return student;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
    }

    public Student updateStudent(Long id, StudentRequest request) {
        Student student = getStudentById(id);

        student.setName(request.getName());
        student.setDepartment(request.getDepartment());
        student.setYear(request.getYear());
        student.setPhone(request.getPhone());
        if (request.getAvatar() != null && !request.getAvatar().isEmpty()) {
            student.setAvatar(request.getAvatar());
        }
        student.setSkills(request.getSkills() != null ? request.getSkills() : "");
        student.setAbout(request.getAbout() != null ? request.getAbout() : "");

        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            student.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return studentRepository.save(student);
    }

    public void resetPassword(com.alumniconnect.dto.ResetPasswordRequest request) {
        Student student = studentRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Student email not found."));

        if (!student.getName().equalsIgnoreCase(request.getName().trim())) {
            throw new InvalidCredentialsException("Student name does not match our records.");
        }

        student.setPassword(passwordEncoder.encode(request.getNewPassword()));
        studentRepository.save(student);
    }
}
