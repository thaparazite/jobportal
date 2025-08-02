package com.sketysoft.jobportal.controller;

import com.sketysoft.jobportal.entity.JobSeekerProfile;
import com.sketysoft.jobportal.entity.Skills;
import com.sketysoft.jobportal.entity.Users;
import com.sketysoft.jobportal.repository.UsersRepository;
import com.sketysoft.jobportal.services.JobSeekerProfileService;
import com.sketysoft.jobportal.util.FileDownloadUtil;
import com.sketysoft.jobportal.util.FileUploadUtil;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Controller
@RequestMapping("job-seeker-profile")
@AllArgsConstructor
public class JobSeekerProfileController {

  private final JobSeekerProfileService jobSeekerProfileService;
  private final UsersRepository usersRepository;

  @GetMapping("/")
  public String jobSeekerProfile(Model model) {
    JobSeekerProfile jobSeekerProfile = new JobSeekerProfile();
    // Fetch the current user's profile
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    List<Skills> skills = new ArrayList<>();// Initialize an empty list of skills

    if (! (authentication instanceof AnonymousAuthenticationToken)) {
      Users user = usersRepository.findByEmail(authentication.getName()).orElseThrow(() -> new UsernameNotFoundException("User not found!"));
      Optional<JobSeekerProfile> seekerProfile = jobSeekerProfileService.getOne(user.getUserId());

      if (seekerProfile.isPresent()) {
        jobSeekerProfile = seekerProfile.get();
        if (jobSeekerProfile.getSkills().isEmpty()) {
          skills.add(new Skills());
          jobSeekerProfile.setSkills(skills);
        }// end of inner if statement
      }// end of inner if statement
    }// end of if statement
    model.addAttribute("profile", jobSeekerProfile);
    model.addAttribute("skills", skills);
    return "job-seeker-profile";
  }// end of userId method

  /**
   * This method handles the request to add a new job seeker profile.
   *
   * @param jobSeekerProfile The JobSeekerProfile object containing the profile details.
   * @param image            The profile photo as a MultipartFile.
   * @param pdf              The resume as a MultipartFile.
   * @param model            The Model object to add attributes for the view.
   *
   * @return A redirect to the dashboard after saving the profile.
   */
  @PostMapping("/addNew")
  public String addNew(JobSeekerProfile jobSeekerProfile, @RequestParam("image") MultipartFile image,
                       @RequestParam("pdf") MultipartFile pdf, Model model) {

    // Authentication to get the current user's profile
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    // If the user is authenticated, set the userId and userAccountId in the userId
    if (! (authentication instanceof AnonymousAuthenticationToken)) {
      Users user = usersRepository.findByEmail(authentication.getName())
                                  .orElseThrow(() -> new UsernameNotFoundException("User not found!"));
      jobSeekerProfile.setUserId(user);
      jobSeekerProfile.setUserAccountId(user.getUserId());
    }// end of if statement

    // Initialize an empty list of skills
    List<Skills> skills = new ArrayList<>();
    // Add skills and profile to the model
    model.addAttribute("skills", skills);
    model.addAttribute("profile", jobSeekerProfile);

    //Iterate through the skills and set the userId for each skill
    for (Skills skill : jobSeekerProfile.getSkills()) {
      skill.setJobSeekerProfile(jobSeekerProfile);
    }// end of for loop

    // Create variables to hold the names of the uploaded files
    String imageName = "";
    String resumeName = "";

    // Check if the image and pdf files are not empty and set their names
    if (! Objects.equals(image.getOriginalFilename(), "")) {
      imageName = StringUtils.cleanPath(Objects.requireNonNull(image.getOriginalFilename()));
      jobSeekerProfile.setProfilePhoto(imageName);
    }// end of if statement

    if (! Objects.equals(pdf.getOriginalFilename(), "")) {
      resumeName = StringUtils.cleanPath(Objects.requireNonNull(pdf.getOriginalFilename()));
      jobSeekerProfile.setResume(resumeName);
    }// end of if statement

    // Save the jobseeker profile to the database
    JobSeekerProfile seekerProfile = jobSeekerProfileService.addNew(jobSeekerProfile);

    /*
     * Save the profile photo and resume to the server.
     * The files are saved in a directory named "photos/jobseeker/{userAccountId}".
     */
    try {
      // Create the upload directory if it doesn't exist
      String uploadDir = "photos/jobseeker/" + seekerProfile.getUserAccountId();
      if (! Objects.equals(image.getOriginalFilename(), "")) {
        FileUploadUtil.saveFile(uploadDir, imageName, image);
      }// end of if statement
      if (! Objects.equals(pdf.getOriginalFilename(), "")) {
        FileUploadUtil.saveFile(uploadDir, resumeName, pdf);
      }// end of if statement
    } catch (IOException e) {
      throw new RuntimeException("Error saving profile photo or resume", e);
    }// end of try-catch block
    return "redirect:/dashboard/";
  }// end of addNew method

  @GetMapping("/{id}")
  public String candidateProfile(@PathVariable("id") int id, Model model) {
    Optional<JobSeekerProfile> seekerProfile = jobSeekerProfileService.getOne(id);
    model.addAttribute("profile", seekerProfile.get());
    return "job-seeker-profile";
  }

  @GetMapping("/downloadResume")
  public ResponseEntity<?> downloadResume(@RequestParam("fileName") String fileName, @RequestParam(value = "userID") String userId) {

    FileDownloadUtil fileDownloadUtil = new FileDownloadUtil();
    Resource resource = null;

    try {
      resource = fileDownloadUtil.getFileAsResource("photos/jobseeker/" + userId, fileName);
    } catch (IOException e) {
      return ResponseEntity.badRequest().build();
    }

    if (resource == null) {
      return new ResponseEntity<>("File not Found!", HttpStatus.NOT_FOUND);
    }

    String contentType = "application/octet-stream";
    String header = "attachment; filename=\"" + resource.getFilename() + "\"";

    return ResponseEntity.ok()
                         .contentType(MediaType.parseMediaType(contentType))
                         .header(HttpHeaders.CONTENT_DISPOSITION, header)
                         .body(resource);
  }// end of downloadResume method

}// end of JobSeekerProfileController class
