package com.alumniconnect.repository;

import com.alumniconnect.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Student database operations.
 * JpaRepository gives us all basic CRUD methods automatically.
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Find student by email (used for login and duplicate check)
    Optional<Student> findByEmail(String email);

    // Check if email already exists (used during registration)
    boolean existsByEmail(String email);

}
