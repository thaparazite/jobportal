package com.sketysoft.jobportal.repository;

import com.sketysoft.jobportal.entity.JobPostActivity;
import com.sketysoft.jobportal.entity.JobSeekerApply;
import com.sketysoft.jobportal.entity.JobSeekerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobSeekerApplyRepository extends JpaRepository<JobSeekerApply, Integer> {

  List<JobSeekerApply> findByUserId(JobSeekerProfile userId);

  List<JobSeekerApply> findByJob(JobPostActivity job);

}// end of JobSeekerApplyRepository interface
