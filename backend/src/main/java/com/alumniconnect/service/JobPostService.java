package com.alumniconnect.service;

import com.alumniconnect.entity.Alumni;
import com.alumniconnect.entity.JobPost;
import com.alumniconnect.repository.AlumniRepository;
import com.alumniconnect.repository.JobPostRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class JobPostService {

    private final JobPostRepository jobPostRepository;
    private final AlumniRepository alumniRepository;

    public JobPostService(JobPostRepository jobPostRepository, AlumniRepository alumniRepository) {
        this.jobPostRepository = jobPostRepository;
        this.alumniRepository = alumniRepository;
    }

    public List<JobPost> getAllJobs() {
        return jobPostRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    public JobPost createJob(Long alumniId, String company, String role, String packageAmount,
                             String deadline, String description, String eligibility,
                             String location, String experienceRequired, String applyLink) {
        Alumni alumni = alumniRepository.findById(alumniId)
                .orElseThrow(() -> new RuntimeException("Alumni not found"));

        JobPost job = new JobPost();
        job.setAlumni(alumni);
        job.setCompany(company);
        job.setRole(role);
        job.setPackageAmount(packageAmount);
        job.setDeadline(deadline);
        job.setDescription(description);
        job.setEligibility(eligibility);
        job.setLocation(location);
        job.setExperienceRequired(experienceRequired);
        job.setApplyLink(applyLink);
        return jobPostRepository.save(job);
    }
}
