package com.alumniconnect.service;

import com.alumniconnect.entity.Alumni;
import com.alumniconnect.repository.*;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class AdminService {

    private final StudentRepository studentRepository;
    private final AlumniRepository alumniRepository;
    private final PostRepository postRepository;
    private final JobPostRepository jobPostRepository;
    private final EventRepository eventRepository;

    public AdminService(StudentRepository studentRepository,
                        AlumniRepository alumniRepository,
                        PostRepository postRepository,
                        JobPostRepository jobPostRepository,
                        EventRepository eventRepository) {
        this.studentRepository = studentRepository;
        this.alumniRepository = alumniRepository;
        this.postRepository = postRepository;
        this.jobPostRepository = jobPostRepository;
        this.eventRepository = eventRepository;
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStudents", studentRepository.count());
        stats.put("totalAlumni", alumniRepository.count());
        stats.put("totalPosts", postRepository.count());
        stats.put("totalJobs", jobPostRepository.count());
        stats.put("totalEvents", eventRepository.count());
        return stats;
    }

    public Alumni verifyAlumni(Long id, String status) {
        Alumni alumni = alumniRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alumni not found"));
        alumni.setStatus(status.toUpperCase());
        return alumniRepository.save(alumni);
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    public void deleteAlumni(Long id) {
        alumniRepository.deleteById(id);
    }
}
