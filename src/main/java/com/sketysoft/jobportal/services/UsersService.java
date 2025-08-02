package com.sketysoft.jobportal.services;

import com.sketysoft.jobportal.entity.JobSeekerProfile;
import com.sketysoft.jobportal.entity.RecruiterProfile;
import com.sketysoft.jobportal.entity.Users;
import com.sketysoft.jobportal.repository.JobSeekerProfileRepository;
import com.sketysoft.jobportal.repository.RecruiterProfileRepository;
import com.sketysoft.jobportal.repository.UsersRepository;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

@Service
@AllArgsConstructor
public class UsersService {

  private final UsersRepository usersRepository;
  private final JobSeekerProfileRepository jobSeekerProfileRepository;
  private final RecruiterProfileRepository recruiterProfileRepository;
  private final PasswordEncoder passwordEncoder;

  /**
   * Adds a new user to the system.
   *
   * @param users the user to be added
   *
   * @return the saved user
   */
  public Users addNewUser(@NotEmpty Users users) {
    users.setActive(true); // Set the user as active by default
    // Set the registration date to the current date
    users.setRegistrationDate(new Date(System.currentTimeMillis()));
    // Encode the user's password before saving
    users.setPassword(passwordEncoder.encode(users.getPassword()));

    // Save the user to the repository
    Users savedUser = usersRepository.save(users);

    // Depending on the user type, create and save the corresponding profile
    int userTypeId = users.getUserTypeId().getUserTypeId();
    // Check the user type and create the appropriate profile
    if (userTypeId == 1) {
      recruiterProfileRepository.save(new RecruiterProfile(savedUser));
    } else {
      jobSeekerProfileRepository.save(new JobSeekerProfile(savedUser));
    }

    return savedUser;// Return the saved user
  }// end of addNewUser method

  public Object getCurrentUserProfile() {
    // Get the current authentication object from the security context
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    // Check if the user is authenticated and not anonymous
    if (! (authentication instanceof AnonymousAuthenticationToken)) {

      // Retrieve the user associated with the authentication
      Users user = getUserByAuthentication(authentication);

      int userId = user.getUserId();// Get the ID of the authenticated user

      // Check if the user has the "Recruiter" authority
      boolean hasRecruiter = authentication.getAuthorities().stream()
                                           .anyMatch(a -> a.getAuthority().equals("Recruiter"));

      // Check the user's type and return the appropriate profile
      if (hasRecruiter) {
        return recruiterProfileRepository.findById(userId).orElse(new RecruiterProfile());
      } else {
        return jobSeekerProfileRepository.findById(userId).orElse(new JobSeekerProfile());
      } // end of if-else block

    } // end of if block
    return null;
  }// end of getCurrentUserProfile method

  /**
   * Finds a user by their email address.
   *
   * @param email the email address of the user to find
   *
   * @return an Optional containing the user if found, or empty if not found
   */
  public Optional<Users> getUserByEmail(String email) {
    return usersRepository.findByEmail(email);
  }// end of findByEmail method

  /**
   * Retrieves the user associated with the given authentication object.
   *
   * @param authentication the authentication object containing user details
   *
   * @return the user associated with the authentication
   *
   * @throws UsernameNotFoundException if no user is found with the given email
   */
  private Users getUserByAuthentication(Authentication authentication) {
    // Get the username (email) from the authentication object
    String username = authentication.getName();
    // Check if the user has the required authority
    return usersRepository.findByEmail(username)
                          .orElseThrow(() -> new UsernameNotFoundException("Could not find user with email: " + username));
  }

  public Users getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    // Check if the user is authenticated and not anonymous
    if (! (authentication instanceof AnonymousAuthenticationToken)) {
      return getUserByAuthentication(authentication);
    }// end of getCurrentUser method

    return null;
  }// end of getCurrentUser method

  public Users findByEmail(String currentUserName) {
    return usersRepository.findByEmail(currentUserName).orElseThrow(() -> new UsernameNotFoundException("User not found!"));
  }

}// end of UsersService class
