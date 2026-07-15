package com.alumniconnect.repository;

import com.alumniconnect.entity.MentorshipRequest;
import com.alumniconnect.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for MentorshipRequest database operations.
 */
@Repository
public interface MentorshipRequestRepository extends JpaRepository<MentorshipRequest, Long> {

    // Get all requests sent by a specific student
    List<MentorshipRequest> findByStudentId(Long studentId);

    // Get all requests received by a specific alumni
    List<MentorshipRequest> findByAlumniId(Long alumniId);

    // Check if student already sent a request to the same alumni
    // Used to prevent duplicate requests
    boolean existsByStudentIdAndAlumniId(Long studentId, Long alumniId);

    // Find a specific request between a student and alumni
    Optional<MentorshipRequest> findByStudentIdAndAlumniId(Long studentId, Long alumniId);

    // Get accepted mentors for a specific student
    List<MentorshipRequest> findByStudentIdAndStatus(Long studentId, RequestStatus status);

    // Get students assigned to a specific alumni (accepted only)
    List<MentorshipRequest> findByAlumniIdAndStatus(Long alumniId, RequestStatus status);

}
