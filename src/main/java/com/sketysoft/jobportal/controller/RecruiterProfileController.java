package com.sketysoft.jobportal.controller;

import com.sketysoft.jobportal.entity.RecruiterProfile;
import com.sketysoft.jobportal.entity.Users;
import com.sketysoft.jobportal.repository.UsersRepository;
import com.sketysoft.jobportal.services.RecruiterProfileService;

import com.sketysoft.jobportal.util.FileUploadUtil;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;
import java.util.Optional;

@Controller
@RequestMapping("/recruiter-profile")
@AllArgsConstructor
public class RecruiterProfileController {

  private final UsersRepository usersRepository;
  private final RecruiterProfileService recruiterProfileService;

  /**
   * Displays the recruiter profile for the authenticated user.
   *
   * @param model the model to add attributes to
   *
   * @return the name of the view to be rendered
   */
  @GetMapping("/")
  public String recruiterProfile(Model model) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (! (authentication instanceof AnonymousAuthenticationToken)) {

      Users user = getUserByEmail(authentication.getName());

      // Get the recruiter profile for the authenticated user
      Optional<RecruiterProfile> recruiterProfile = recruiterProfileService.getOne(user.getUserId());
      // If the recruiter profile is present, add it to the model
      recruiterProfile.ifPresent(profile -> model.addAttribute("profile", profile));

    }// end of if statement

    return "recruiter_profile"; // Return the name of the view to be rendered
  }// end of recruiterProfile method

  /**
   * Adds a new recruiter profile.
   *
   * @param recruiterProfile the recruiter profile to be added
   * @param multipartFile    the profile photo file to be uploaded
   * @param model            the model to add attributes to
   *
   * @return a redirect to the dashboard after adding the profile
   */
  @PostMapping("/addNew")
  public String addNew(RecruiterProfile recruiterProfile, @RequestParam("image") MultipartFile multipartFile, Model model) {
    // Get the current authentication object from the security context
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    // Check if the user is authenticated and not anonymous
    if (! (authentication instanceof AnonymousAuthenticationToken)) {
      Users user = getUserByEmail(authentication.getName());// Retrieve the user by email
      recruiterProfile.setUserId(user);// Set the user for the recruiter profile
      recruiterProfile.setUserAccountId(user.getUserId());// Set the user account ID for the recruiter profile
    }// end of if statement

    // Add the profile to the model
    model.addAttribute("profile", recruiterProfile);

    String fileName = "";

    // Check if the multipart file is not empty
    if (! Objects.equals(multipartFile.getOriginalFilename(), "")) {
      //
      fileName = StringUtils.cleanPath(Objects.requireNonNull(multipartFile.getOriginalFilename()));

      // Set the file name in the recruiter profile
      recruiterProfile.setProfilePhoto(fileName);
    }// end of if statement

    // Save the recruiter profile using the recruiterProfileService
    RecruiterProfile savedProfile = recruiterProfileService.addNew(recruiterProfile);// Save the recruiter profile

    // Set the upload directory for the profile photo
    String uploadDir = "photos/recruiter/" + savedProfile.getUserAccountId();

    /*
     * Using try-catch to handle any exceptions that may occur during file upload
     * while saving the profile photo.
     */
    try {
      // Save the file to the specified upload directory
      FileUploadUtil.saveFile(uploadDir, fileName, multipartFile);
    } catch (Exception e) {
      System.out.println("Could not save the file: " + e.getMessage());
    }// end of try-catch block

    return "redirect:/dashboard/"; // Redirect to the dashboard after adding the profile

  }// end of addNew method

  /**
   * Retrieves a user by their email address.
   *
   * @param name the email address of the user
   *
   * @return the user associated with the given email
   *
   * @throws UsernameNotFoundException if no user is found with the given email
   */
  private Users getUserByEmail(String name) {
    return usersRepository.findByEmail(name)
                          .orElseThrow(() -> new UsernameNotFoundException("Username not found!"));
  }// end of getUserByEmail method

}// end of RecruiterProfileController class
