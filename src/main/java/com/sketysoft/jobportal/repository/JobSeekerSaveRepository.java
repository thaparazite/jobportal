package com.sketysoft.jobportal.repository;


import com.sketysoft.jobportal.entity.JobPostActivity;
import com.sketysoft.jobportal.entity.JobSeekerProfile;
import com.sketysoft.jobportal.entity.JobSeekerSave;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobSeekerSaveRepository extends JpaRepository<JobSeekerSave, Integer> {

  List<JobSeekerSave> findByUserId(JobSeekerProfile userAccountId);

  List<JobSeekerSave> findByJob(JobPostActivity job);

}// end of JobSeekerSaveRepository class
