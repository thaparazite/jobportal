package com.sketysoft.jobportal.controller;

import com.sketysoft.jobportal.entity.*;
import com.sketysoft.jobportal.services.*;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Controller
@AllArgsConstructor
public class JobSeekerApplyController {

  private final JobPostActivityService jobPostActivityService;
  private final UsersService usersService;
  private final JobSeekerApplyService jobSeekerApplyService;
  private final JobSeekerSaveService jobSeekerSaveService;
  private final RecruiterProfileService recruiterProfileService;
  private final JobSeekerProfileService jobSeekerProfileService;

  @GetMapping("job-details-apply/{id}")
  public String display(@PathVariable("id") int id, Model model) {

    JobPostActivity jobDetails = jobPostActivityService.getOne(id);

    List<JobSeekerApply> jobSeekerApplyList = jobSeekerApplyService.getJobCandidates(jobDetails);
    List<JobSeekerSave> jobSeekerSavedList = jobSeekerSaveService.getJobCandidates(jobDetails);

    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (! (authentication instanceof AnonymousAuthenticationToken)) {
      boolean isRecruiter = authentication.getAuthorities()
                                          .stream()
                                          .anyMatch(a -> a.getAuthority().equals("Recruiter"));
      if (isRecruiter) {
        RecruiterProfile user = recruiterProfileService.getRecruiterProfile();
        if (user != null) {
          model.addAttribute("applyList", jobSeekerApplyList);
        }// end of if statement
      } else {

        JobSeekerProfile user = jobSeekerProfileService.getJobSeekerProfile();

        if (user != null) {
          boolean exists = false;
          boolean saved = false;
          for (JobSeekerApply jobSeekerApply : jobSeekerApplyList) {
            if (Objects.equals(jobSeekerApply.getUserId().getUserAccountId(), user.getUserAccountId())) {
              exists = true;
              break;
            }// end of if statement
          }// end of for loop

          for (JobSeekerSave jobSeekerSave : jobSeekerSavedList) {
            if (Objects.equals(jobSeekerSave.getUserId().getUserAccountId(), user.getUserAccountId())) {
              saved = true;
              break;
            }// end of if statement
          }// end of for loop

          model.addAttribute("alreadyApplied", exists);
          model.addAttribute("alreadySaved", saved);

        }// end of if statement

      }// end of if/else statement

    }// end of if statement


    JobSeekerApply jobSeekerApply = new JobSeekerApply();
    model.addAttribute("applyJob", jobSeekerApply);

    model.addAttribute("jobDetails", jobDetails);
    model.addAttribute("user", usersService.getCurrentUserProfile());

    return "job-details";
  }// end of display method

  @PostMapping("/job-details/apply/{id}")
  public String apply(@PathVariable("id") int id, JobSeekerApply jobSeekerApply) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (! (authentication instanceof AnonymousAuthenticationToken)) {

      String currentUserName = authentication.getName();
      Users user = usersService.findByEmail(currentUserName);

      Optional<JobSeekerProfile> seekerProfile = jobSeekerProfileService.getOne(user.getUserId());

      JobPostActivity jobPostActivity = jobPostActivityService.getOne(id);

      if (seekerProfile.isPresent() || jobPostActivity != null) {
        jobSeekerApply = new JobSeekerApply();
        jobSeekerApply.setUserId(seekerProfile.get());
        jobSeekerApply.setJob(jobPostActivity);
        jobSeekerApply.setApplyDate(new Date());
      } else {
        throw new RuntimeException("User not found!");
      }
      jobSeekerApplyService.addNew(jobSeekerApply);
    }
    return "redirect:/dashboard/";
  }

}// end of JobSeekerApplyController class
