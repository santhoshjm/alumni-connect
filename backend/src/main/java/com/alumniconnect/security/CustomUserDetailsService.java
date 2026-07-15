package com.alumniconnect.security;

import com.alumniconnect.entity.Admin;
import com.alumniconnect.entity.Alumni;
import com.alumniconnect.entity.Student;
import com.alumniconnect.repository.AdminRepository;
import com.alumniconnect.repository.AlumniRepository;
import com.alumniconnect.repository.StudentRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;
    private final AlumniRepository alumniRepository;
    private final StudentRepository studentRepository;

    public CustomUserDetailsService(AdminRepository adminRepository,
                                    AlumniRepository alumniRepository,
                                    StudentRepository studentRepository) {
        this.adminRepository = adminRepository;
        this.alumniRepository = alumniRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 1. Try Admin
        var adminOpt = adminRepository.findByEmail(email);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            return User.withUsername(admin.getEmail())
                    .password(admin.getPassword())
                    .roles("ADMIN")
                    .build();
        }

        // 2. Try Alumni
        var alumniOpt = alumniRepository.findByEmail(email);
        if (alumniOpt.isPresent()) {
            Alumni alumni = alumniOpt.get();
            return User.withUsername(alumni.getEmail())
                    .password(alumni.getPassword())
                    .roles("ALUMNI")
                    .build();
        }

        // 3. Try Student
        var studentOpt = studentRepository.findByEmail(email);
        if (studentOpt.isPresent()) {
            Student student = studentOpt.get();
            return User.withUsername(student.getEmail())
                    .password(student.getPassword())
                    .roles("STUDENT")
                    .build();
        }

        throw new UsernameNotFoundException("User not found with email: " + email);
    }
}
