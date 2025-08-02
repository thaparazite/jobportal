package com.sketysoft.jobportal.controller;

import com.sketysoft.jobportal.entity.JobPostActivity;
import com.sketysoft.jobportal.entity.JobSeekerProfile;
import com.sketysoft.jobportal.entity.JobSeekerSave;
import com.sketysoft.jobportal.entity.Users;
import com.sketysoft.jobportal.services.JobPostActivityService;
import com.sketysoft.jobportal.services.JobSeekerProfileService;
import com.sketysoft.jobportal.services.JobSeekerSaveService;
import com.sketysoft.jobportal.services.UsersService;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@AllArgsConstructor
public class JobSeekerSaveController {

  private final UsersService usersService;
  private final JobSeekerProfileService jobSeekerProfileService;
  private final JobSeekerSaveService jobSeekerSaveService;
  private final JobPostActivityService jobPostActivityService;

  @PostMapping("job-details/save/{id}")
  public String save(@PathVariable("id") int id, JobSeekerSave jobSeekerSave) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (! (authentication instanceof AnonymousAuthenticationToken)) {
      String currentUserName = authentication.getName();
      Users user = usersService.findByEmail(currentUserName);
      Optional<JobSeekerProfile> seekerProfile = jobSeekerProfileService.getOne(user.getUserId());
      JobPostActivity jobPostActivity = jobPostActivityService.getOne(id);
      if (seekerProfile.isPresent() && jobPostActivity != null) {
        jobSeekerSave = new JobSeekerSave();
        jobSeekerSave.setJob(jobPostActivity);
        jobSeekerSave.setUserId(seekerProfile.get());
      } else {
        throw new RuntimeException("User not found");
      }// end of if/else statement
    }
    jobSeekerSaveService.addNew(jobSeekerSave);

    return "redirect:/dashboard/";
  }// end of save method

  @GetMapping("saved-jobs/")
  public String savedJobs(Model model) {
    List<JobPostActivity> jobPost = new ArrayList<>();
    Object currentUserProfile = usersService.getCurrentUserProfile();
    List<JobSeekerSave> candidatesSavedJobs = jobSeekerSaveService.getCandidatesJobs((JobSeekerProfile) currentUserProfile);

    for (JobSeekerSave jobSeekerSave : candidatesSavedJobs) {
      jobPost.add(jobSeekerSave.getJob());
    }

    model.addAttribute("jobPost", jobPost);
    model.addAttribute("user", currentUserProfile);

    return "saved-jobs";
  }

}// end of JobSeekerSaveController class
