package com.alumniconnect.service;

import com.alumniconnect.dto.MentorshipRequestDto;
import com.alumniconnect.entity.Alumni;
import com.alumniconnect.entity.MentorshipRequest;
import com.alumniconnect.entity.RequestStatus;
import com.alumniconnect.entity.Student;
import com.alumniconnect.exception.DuplicateResourceException;
import com.alumniconnect.exception.ResourceNotFoundException;
import com.alumniconnect.entity.ChatRoom;
import com.alumniconnect.repository.AlumniRepository;
import com.alumniconnect.repository.ChatRoomRepository;
import com.alumniconnect.repository.MentorshipRequestRepository;
import com.alumniconnect.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for MentorshipRequest operations.
 * Handles send, accept, reject, cancel, and view operations.
 */
@Service
public class MentorshipRequestService {

    // Constructor injection for all repositories
    private final MentorshipRequestRepository requestRepository;
    private final StudentRepository studentRepository;
    private final AlumniRepository alumniRepository;
    private final ChatRoomRepository chatRoomRepository;

    public MentorshipRequestService(MentorshipRequestRepository requestRepository,
                                     StudentRepository studentRepository,
                                     AlumniRepository alumniRepository,
                                     ChatRoomRepository chatRoomRepository) {
        this.requestRepository = requestRepository;
        this.studentRepository = studentRepository;
        this.alumniRepository = alumniRepository;
        this.chatRoomRepository = chatRoomRepository;
    }

    /**
     * Student sends a mentorship request to an alumni.
     * Prevents duplicate requests (same student to same alumni).
     */
    public MentorshipRequest sendRequest(MentorshipRequestDto dto) {
        // Check if student exists
        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + dto.getStudentId()));

        // Check if alumni exists
        Alumni alumni = alumniRepository.findById(dto.getAlumniId())
                .orElseThrow(() -> new ResourceNotFoundException("Alumni not found with ID: " + dto.getAlumniId()));

        // Check if a request already exists between this student and alumni
        if (requestRepository.existsByStudentIdAndAlumniId(dto.getStudentId(), dto.getAlumniId())) {
            throw new DuplicateResourceException("You have already sent a request to this alumni.");
        }

        // Create new mentorship request
        MentorshipRequest request = new MentorshipRequest();
        request.setStudent(student);
        request.setAlumni(alumni);
        request.setStatus(RequestStatus.PENDING);
        request.setRequestDate(LocalDate.now());

        return requestRepository.save(request);
    }

    /**
     * Alumni accepts a mentorship request.
     * Sets status to ACCEPTED and records response date.
     */
    public MentorshipRequest acceptRequest(Long requestId) {
        MentorshipRequest request = getRequestById(requestId);
        request.setStatus(RequestStatus.ACCEPTED);
        request.setResponseDate(LocalDate.now());
        
        // Auto-create chat room for accepted request
        String roomId = "student_" + request.getStudent().getId() + "_alumni_" + request.getAlumni().getId();
        if (!chatRoomRepository.existsById(roomId)) {
            ChatRoom chatRoom = new ChatRoom(roomId, request.getStudent(), request.getAlumni());
            chatRoomRepository.save(chatRoom);
        }
        
        return requestRepository.save(request);
    }

    /**
     * Alumni rejects a mentorship request.
     * Sets status to REJECTED and records response date.
     */
    public MentorshipRequest rejectRequest(Long requestId) {
        MentorshipRequest request = getRequestById(requestId);
        request.setStatus(RequestStatus.REJECTED);
        request.setResponseDate(LocalDate.now());
        return requestRepository.save(request);
    }

    /**
     * Alumni blocks a mentorship request.
     * Sets status to BLOCKED and records response date.
     */
    public MentorshipRequest blockRequest(Long requestId) {
        MentorshipRequest request = getRequestById(requestId);
        request.setStatus(RequestStatus.BLOCKED);
        request.setResponseDate(LocalDate.now());
        return requestRepository.save(request);
    }

    /**
     * Student cancels their own mentorship request.
     * Sets status to CANCELLED.
     */
    public MentorshipRequest cancelRequest(Long requestId) {
        MentorshipRequest request = getRequestById(requestId);
        request.setStatus(RequestStatus.CANCELLED);
        return requestRepository.save(request);
    }

    /**
     * Get all mentorship requests sent by a student.
     */
    public List<MentorshipRequest> getRequestsByStudent(Long studentId) {
        return requestRepository.findByStudentId(studentId);
    }

    /**
     * Get all mentorship requests received by an alumni.
     */
    public List<MentorshipRequest> getRequestsByAlumni(Long alumniId) {
        return requestRepository.findByAlumniId(alumniId);
    }

    /**
     * Helper method to find a request by ID or throw exception.
     */
    private MentorshipRequest getRequestById(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mentorship request not found with ID: " + id));
    }

}
