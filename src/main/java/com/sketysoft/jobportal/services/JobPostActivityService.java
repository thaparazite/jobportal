package com.sketysoft.jobportal.services;

import com.sketysoft.jobportal.entity.*;
import com.sketysoft.jobportal.repository.JobPostActivityRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class JobPostActivityService {

  public final JobPostActivityRepository jobPostActivityRepository;

  public JobPostActivity addNew(JobPostActivity jobPostActivity) {
    return jobPostActivityRepository.save(jobPostActivity);
  }// end of addNew method

  public List<RecruiterJobsDTO> getRecruiterJobs(int recruiter) {
    List<IRecruiterJobs> recruiterJobsDtos = jobPostActivityRepository.getRecruiterJobs(recruiter);
    List<RecruiterJobsDTO> recruiterJobsDtosList = new ArrayList<>();

    for (IRecruiterJobs rec : recruiterJobsDtos) {
      JobLocation jobLocation =
      new JobLocation(rec.getLocationId(), rec.getCity(), rec.getState(), rec.getCountry());

      JobCompany company = new JobCompany(rec.getCompanyId(), rec.getName(), "");

      recruiterJobsDtosList.add(new RecruiterJobsDTO(rec.getTotalCandidates(), rec.getJob_post_id(),
                                                     rec.getJob_title(), jobLocation, company
      ));
    }// end of for loop
    return recruiterJobsDtosList;
  }// end of getRecruiterJobs method

  public JobPostActivity getOne(int id) {
    return jobPostActivityRepository.findById(id).orElseThrow(() -> new RuntimeException("Job post with id: " + id + " was NOT found!"));
  }// end of getOne method

  public List<JobPostActivity> getAll() {
    return jobPostActivityRepository.findAll();
  }// end of getAll method

  public List<JobPostActivity> searchJobs(String job, String location, List<String> type, List<String> remote, LocalDate searchDate) {
    return Objects.isNull(searchDate) ? jobPostActivityRepository.searchWithoutDate(job, location, remote, type)
           : jobPostActivityRepository.search(job, location, remote, type, searchDate);
  }// end of searchJobs method

}// end of JobPostActivityService class
