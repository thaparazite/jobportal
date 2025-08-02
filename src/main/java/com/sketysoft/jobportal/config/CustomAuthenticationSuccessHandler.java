package com.sketysoft.jobportal.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

  @Override
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
      Authentication authentication) throws IOException, ServletException {
    // Get the authenticated user's details
    UserDetails userDetails = (UserDetails) authentication.getPrincipal();

    String username = userDetails.getUsername();// Get the username of the authenticated user

    // Print a message to the console to indicate successful login
    System.out.println("User " + username + " has successfully logged in.");

    // Check if the user has the Job Seeker role
    boolean hasJobseekerRole = authentication.getAuthorities()
        .stream()
        .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("Job Seeker"));
    // Check if the user has the Recruiter role
    boolean hasRecruiterRole = authentication.getAuthorities()
        .stream()
        .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("Recruiter"));
    // Redirect based on the user's role
    if (hasRecruiterRole || hasJobseekerRole) {
      response.sendRedirect("/dashboard/");
    } // end of if statement

  }// end of onAuthenticationSuccess method

}// end of CustomSuccessHandler class
