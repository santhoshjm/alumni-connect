package com.alumniconnect.repository;

import com.alumniconnect.entity.JobPost;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JobPostRepository extends JpaRepository<JobPost, Long> {
    List<JobPost> findByAlumniId(Long alumniId, Sort sort);
}
