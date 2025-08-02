package com.sketysoft.jobportal.services;

import com.sketysoft.jobportal.entity.JobPostActivity;
import com.sketysoft.jobportal.entity.JobSeekerProfile;
import com.sketysoft.jobportal.entity.JobSeekerSave;
import com.sketysoft.jobportal.repository.JobSeekerSaveRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class JobSeekerSaveService {

  private final JobSeekerSaveRepository jobSeekerSaveRepository;

  // Get all saved jobs for a jobseeker
  public List<JobSeekerSave> getCandidatesJobs(JobSeekerProfile userAccountId) {
    return jobSeekerSaveRepository.findByUserId(userAccountId);
  }// end of getCandidatesJobs method

  public List<JobSeekerSave> getJobCandidates(JobPostActivity job) {
    return jobSeekerSaveRepository.findByJob(job);
  }

  public void addNew(JobSeekerSave jobSeekerSave) {
    jobSeekerSaveRepository.save(jobSeekerSave);
  }// end of addNew method

}// end of JobSeekerSaveService class
