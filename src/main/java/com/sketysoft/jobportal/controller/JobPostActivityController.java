package com.sketysoft.jobportal.controller;

import com.sketysoft.jobportal.entity.*;
import com.sketysoft.jobportal.services.JobPostActivityService;
import com.sketysoft.jobportal.services.JobSeekerApplyService;
import com.sketysoft.jobportal.services.JobSeekerSaveService;
import com.sketysoft.jobportal.services.UsersService;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Controller
@AllArgsConstructor
public class JobPostActivityController {

  private final UsersService usersService;
  private final JobPostActivityService jobPostActivityService;
  private final JobSeekerApplyService jobSeekerApplyService;
  private final JobSeekerSaveService jobSeekerSaveService;

  @GetMapping("/dashboard/")
  public String searchJobs(Model model, @RequestParam(value = "job", required = false) String job,
                           @RequestParam(value = "location", required = false) String location,
                           @RequestParam(value = "partTime", required = false) String partTime,
                           @RequestParam(value = "fullTime", required = false) String fullTime,
                           @RequestParam(value = "freelance", required = false) String freelance,
                           @RequestParam(value = "internship", required = false) String internship,
                           @RequestParam(value = "remoteOnly", required = false) String remoteOnly,
                           @RequestParam(value = "officeOnly", required = false) String officeOnly,
                           @RequestParam(value = "partialRemote", required = false) String partialRemote,
                           @RequestParam(value = "today", required = false) boolean today,
                           @RequestParam(value = "days7", required = false) boolean days7,
                           @RequestParam(value = "days30", required = false) boolean days30) {

    setSearchCriteriaAttributes(model, partTime, fullTime, freelance, internship, remoteOnly, officeOnly, partialRemote,
                                today, days7, days30, job, location);

    List<JobPostActivity> jobPost = getFilteredJobPosts(job, location, partTime, fullTime, freelance, internship,
                                                        remoteOnly, officeOnly, partialRemote, today, days7, days30);

    // Fetch the current user's profile
    Object currentUserProfile = usersService.getCurrentUserProfile();

    // Check if the user is authenticated
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    // If the user is authenticated, add their username to the model
    if (! (authentication instanceof AnonymousAuthenticationToken)) {
      String currentUserName = authentication.getName();// Get the username of the authenticated user
      model.addAttribute("username", currentUserName);// Add the username to the model

      // Check if the current user is a recruiter
      boolean hasRecruiter = authentication.getAuthorities().stream()
                                           .anyMatch(a -> a.getAuthority().equals("Recruiter"));

      if (hasRecruiter) {
        List<RecruiterJobsDTO> recruiterJobs = jobPostActivityService.getRecruiterJobs(
        ((RecruiterProfile) currentUserProfile).getUserAccountId());
        model.addAttribute("jobPost", recruiterJobs);
      } else {
        List<JobSeekerApply> jobSeekerApplyList = jobSeekerApplyService.getCandidatesJobs(
        (JobSeekerProfile) currentUserProfile);
        List<JobSeekerSave> jobSeekerSavedList = jobSeekerSaveService.getCandidatesJobs(
        (JobSeekerProfile) currentUserProfile);

        boolean exist;
        boolean saved;

        for (JobPostActivity jobActivity : jobPost) {
          exist = false;
          saved = false;
          for (JobSeekerApply jobSeekerApply : jobSeekerApplyList) {
            if (Objects.equals(jobActivity.getJobPostId(), jobSeekerApply.getJob().getJobPostId())) {
              jobActivity.setIsActive(true);
              exist = true;
              break;
            }// end of if statement

          }// end of inner for loop
          for (JobSeekerSave jobSeekerSave : jobSeekerSavedList) {
            if (Objects.equals(jobActivity.getJobPostId(), jobSeekerSave.getJob().getJobPostId())) {
              jobActivity.setIsSaved(true);
              saved = true;
              break;
            }// end of if statement
          }// end of inner for loop

          if (! exist) {
            jobActivity.setIsActive(false);
          }// end of if statement
          if (! saved) {
            jobActivity.setIsSaved(false);
          }// end of if statement
          model.addAttribute("jobPost", jobPost);
        }// end of for loop

      }// end of inner if-else statement

    }// end of if statement

    // Add the current user's profile to the model
    model.addAttribute("user", currentUserProfile);

    return "dashboard";
  }// end of searchJobs method

  /**
   * This method handles the request to display the add jobs page.
   * It initializes a new JobPostActivity object and adds it to the model.
   *
   * @param model the model to which attributes are added
   *
   * @return the name of the view to be rendered
   */
  @GetMapping("/dashboard/add")
  public String addJobs(Model model) {
    model.addAttribute("jobPostActivity", new JobPostActivity());
    model.addAttribute("user", usersService.getCurrentUserProfile());
    return "add-jobs";
  }// end of addJobs method

  @PostMapping("/dashboard/addNew")
  public String addNew(JobPostActivity jobPostActivity, Model model) {

    Users user = usersService.getCurrentUser();
    if (user != null) {
      jobPostActivity.setPostedById(user);
    }

    jobPostActivity.setPostedDate(new Date());
    model.addAttribute("jobPostActivity", jobPostActivity);
    JobPostActivity savedJob = jobPostActivityService.addNew(jobPostActivity);
    return "redirect:/dashboard/";
  }// end of addNew method

  @PostMapping("/dashboard/edit/{id}")
  public String editJob(@PathVariable("id") int id, Model model) {
    JobPostActivity jobPostActivity = jobPostActivityService.getOne(id);
    model.addAttribute("jobPostActivity", jobPostActivity);
    model.addAttribute("user", usersService.getCurrentUserProfile());
    return "add-jobs";
  }// end of editJob method

  @GetMapping("global-search/")
  public String globalSearch(Model model, @RequestParam(value = "job", required = false) String job,
                             @RequestParam(value = "location", required = false) String location,
                             @RequestParam(value = "partTime", required = false) String partTime,
                             @RequestParam(value = "fullTime", required = false) String fullTime,
                             @RequestParam(value = "freelance", required = false) String freelance,
                             @RequestParam(value = "internship", required = false) String internship,
                             @RequestParam(value = "remoteOnly", required = false) String remoteOnly,
                             @RequestParam(value = "officeOnly", required = false) String officeOnly,
                             @RequestParam(value = "partialRemote", required = false) String partialRemote,
                             @RequestParam(value = "today", required = false) boolean today,
                             @RequestParam(value = "days7", required = false) boolean days7,
                             @RequestParam(value = "days30", required = false) boolean days30) {

    setSearchCriteriaAttributes(model, partTime, fullTime, freelance, internship, remoteOnly, officeOnly, partialRemote,
                                today, days7, days30, job, location);

    List<JobPostActivity> jobPost = getFilteredJobPosts(job, location, partTime, fullTime, freelance, internship,
                                                        remoteOnly, officeOnly, partialRemote, today, days7, days30);

    model.addAttribute("jobPost", jobPost);

    return "global-search";

  }// end of globalSearch method

  private void setSearchCriteriaAttributes(Model model, String partTime, String fullTime, String freelance,
                                           String internship, String remoteOnly, String officeOnly,
                                           String partialRemote, boolean today, boolean days7, boolean days30,
                                           String job, String location) {

    model.addAttribute("partTime", Objects.equals(partTime, "Part-Time"));
    model.addAttribute("fullTime", Objects.equals(fullTime, "Full-Time"));
    model.addAttribute("freelance", Objects.equals(freelance, "Freelance"));
    model.addAttribute("internship", Objects.equals(internship, "Internship"));

    model.addAttribute("remoteOnly", Objects.equals(remoteOnly, "Remote-Only"));
    model.addAttribute("officeOnly", Objects.equals(officeOnly, "Office-Only"));
    model.addAttribute("partialRemote", Objects.equals(partialRemote, "Partial-Remote"));

    model.addAttribute("today", today);
    model.addAttribute("days7", days7);
    model.addAttribute("days30", days30);

    model.addAttribute("job", job);
    model.addAttribute("location", location);

  }// end of setSearchCriteriaAttributes method

  private List<JobPostActivity> getFilteredJobPosts(String job, String location, String partTime, String fullTime,
                                                    String freelance, String internship, String remoteOnly,
                                                    String officeOnly, String partialRemote, boolean today,
                                                    boolean days7, boolean days30) {
    LocalDate searchDate = null;
    boolean dateSearchFlag = true;
    boolean remote = true;
    boolean type = true;

    if (days30) {
      searchDate = LocalDate.now().minusDays(30);
    } else if (days7) {
      searchDate = LocalDate.now().minusDays(7);
    } else if (today) {
      searchDate = LocalDate.now();
    } else {
      dateSearchFlag = false;
    }

    if (partTime == null && fullTime == null && freelance == null && internship == null) {
      partTime = "Part-Time";
      fullTime = "Full-Time";
      freelance = "Freelance";
      internship = "Internship";
      remote = false;
    }

    if (officeOnly == null && remoteOnly == null && partialRemote == null) {
      officeOnly = "Office-Only";
      remoteOnly = "Remote-Only";
      partialRemote = "Partial-Remote";
      type = false;
    }

    if (! dateSearchFlag && ! remote && ! type && ! StringUtils.hasText(job) && ! StringUtils.hasText(location)) {
      return jobPostActivityService.getAll();
    } else {
      return jobPostActivityService.searchJobs(job, location, Arrays.asList(partTime, fullTime, freelance, internship),
                                               Arrays.asList(remoteOnly, officeOnly, partialRemote), searchDate);
    }
  }

}// end of JobPostActivityController class
