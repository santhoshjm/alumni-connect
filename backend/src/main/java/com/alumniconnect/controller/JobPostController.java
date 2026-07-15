package com.alumniconnect.controller;

import com.alumniconnect.entity.JobPost;
import com.alumniconnect.service.JobPostService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/placements")
public class JobPostController {

    private final JobPostService jobPostService;

    public JobPostController(JobPostService jobPostService) {
        this.jobPostService = jobPostService;
    }

    @GetMapping
    public ResponseEntity<List<JobPost>> getAllJobs() {
        return ResponseEntity.ok(jobPostService.getAllJobs());
    }

    @PostMapping
    public ResponseEntity<JobPost> createJob(@RequestParam Long alumniId,
                                             @RequestBody Map<String, String> body) {
        JobPost job = jobPostService.createJob(
                alumniId,
                body.get("company"),
                body.get("role"),
                body.get("packageAmount"),
                body.get("deadline"),
                body.get("description"),
                body.get("eligibility"),
                body.get("location"),
                body.get("experienceRequired"),
                body.get("applyLink")
        );
        return ResponseEntity.ok(job);
    }
}
