package com.alumniconnect.controller;

import com.alumniconnect.dto.MentorshipRequestDto;
import com.alumniconnect.entity.MentorshipRequest;
import com.alumniconnect.service.MentorshipRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Mentorship Request APIs.
 *
 * Base URL: /requests
 *
 * POST /requests/send              -> Student sends a request to alumni
 * PUT  /requests/accept/{id}       -> Alumni accepts a request
 * PUT  /requests/reject/{id}       -> Alumni rejects a request
 * PUT  /requests/cancel/{id}       -> Student cancels a request
 * GET  /requests/student/{id}      -> Get all requests by a student
 * GET  /requests/alumni/{id}       -> Get all requests received by alumni
 */
@RestController
@RequestMapping("/requests")
public class MentorshipRequestController {

    // Constructor injection
    private final MentorshipRequestService requestService;

    public MentorshipRequestController(MentorshipRequestService requestService) {
        this.requestService = requestService;
    }

    /**
     * POST /requests/send
     * Student sends a mentorship request to an alumni.
     *
     * Request Body (JSON):
     * {
     *   "studentId": 1,
     *   "alumniId": 3
     * }
     */
    @PostMapping("/send")
    public ResponseEntity<MentorshipRequest> sendRequest(@RequestBody MentorshipRequestDto dto) {
        MentorshipRequest request = requestService.sendRequest(dto);
        return new ResponseEntity<>(request, HttpStatus.CREATED); // 201 Created
    }

    /**
     * PUT /requests/accept/{id}
     * Alumni accepts the mentorship request with the given ID.
     */
    @PutMapping("/accept/{id}")
    public ResponseEntity<MentorshipRequest> acceptRequest(@PathVariable Long id) {
        MentorshipRequest request = requestService.acceptRequest(id);
        return ResponseEntity.ok(request);
    }

    /**
     * PUT /requests/reject/{id}
     * Alumni rejects the mentorship request with the given ID.
     */
    @PutMapping("/reject/{id}")
    public ResponseEntity<MentorshipRequest> rejectRequest(@PathVariable Long id) {
        MentorshipRequest request = requestService.rejectRequest(id);
        return ResponseEntity.ok(request);
    }

    /**
     * PUT /requests/block/{id}
     * Alumni blocks the mentorship request with the given ID.
     */
    @PutMapping("/block/{id}")
    public ResponseEntity<MentorshipRequest> blockRequest(@PathVariable Long id) {
        MentorshipRequest request = requestService.blockRequest(id);
        return ResponseEntity.ok(request);
    }

    /**
     * PUT /requests/cancel/{id}
     * Student cancels their mentorship request with the given ID.
     */
    @PutMapping("/cancel/{id}")
    public ResponseEntity<MentorshipRequest> cancelRequest(@PathVariable Long id) {
        MentorshipRequest request = requestService.cancelRequest(id);
        return ResponseEntity.ok(request);
    }

    /**
     * GET /requests/student/{studentId}
     * Get all mentorship requests sent by a specific student.
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<MentorshipRequest>> getRequestsByStudent(@PathVariable Long studentId) {
        List<MentorshipRequest> requests = requestService.getRequestsByStudent(studentId);
        return ResponseEntity.ok(requests);
    }

    /**
     * GET /requests/alumni/{alumniId}
     * Get all mentorship requests received by a specific alumni.
     */
    @GetMapping("/alumni/{alumniId}")
    public ResponseEntity<List<MentorshipRequest>> getRequestsByAlumni(@PathVariable Long alumniId) {
        List<MentorshipRequest> requests = requestService.getRequestsByAlumni(alumniId);
        return ResponseEntity.ok(requests);
    }

}
