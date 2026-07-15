package com.alumniconnect.repository;

import com.alumniconnect.entity.Alumni;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlumniRepository extends JpaRepository<Alumni, Long> {

    Optional<Alumni> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Alumni> findByStatus(String status);
    
    List<Alumni> findByStatus(String status, Sort sort);

    @Query("SELECT a FROM Alumni a WHERE a.status = 'APPROVED' AND (" +
           "LOWER(a.name) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(a.company) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(a.designation) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(a.department) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(a.skills) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(a.batch) LIKE LOWER(CONCAT('%', :kw, '%')))")
    List<Alumni> searchApprovedAlumni(@Param("kw") String keyword, Sort sort);
}
