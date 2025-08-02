package com.sketysoft.jobportal.services;

import com.sketysoft.jobportal.entity.JobSeekerProfile;
import com.sketysoft.jobportal.entity.Users;
import com.sketysoft.jobportal.repository.JobSeekerProfileRepository;
import com.sketysoft.jobportal.repository.UsersRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class JobSeekerProfileService {

  private final JobSeekerProfileRepository jobSeekerProfileRepository;
  private final UsersRepository usersRepository;

  /**
   * This method retrieves a JobSeekerProfile by its ID.
   *
   * @param id The ID of the JobSeekerProfile to retrieve.
   *
   * @return An Optional containing the JobSeekerProfile if found, or empty if not found.
   */
  public Optional<JobSeekerProfile> getOne(Integer id) {
    return jobSeekerProfileRepository.findById(id);
  }// end of getOne method

  /**
   * This method saves a new JobSeekerProfile to the database.
   *
   * @param jobSeekerProfile The JobSeekerProfile object to be saved.
   */
  public JobSeekerProfile addNew(JobSeekerProfile jobSeekerProfile) {
    return jobSeekerProfileRepository.save(jobSeekerProfile);
  }// end of addNew method

  public JobSeekerProfile getJobSeekerProfile() {

    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (! (authentication instanceof AnonymousAuthenticationToken)) {
      String userName = authentication.getName();
      Users users = usersRepository.findByEmail(userName)
                                   .orElseThrow(() -> new UsernameNotFoundException("User Not Found!"));
      Optional<JobSeekerProfile> recruiterProfile = getOne(users.getUserId());
      return recruiterProfile.orElseThrow(() -> new UsernameNotFoundException("User Not Found!"));
    } else {
      return null;
    }// end of if/else

  }

}// end of JobSeekerProfileService class
