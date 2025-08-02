package com.sketysoft.jobportal.services;


import com.sketysoft.jobportal.entity.RecruiterProfile;
import com.sketysoft.jobportal.entity.Users;
import com.sketysoft.jobportal.repository.RecruiterProfileRepository;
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
public class RecruiterProfileService {

  private final RecruiterProfileRepository recruiterProfileRepository;
  private final UsersRepository usersRepository;

  public Optional<RecruiterProfile> getOne(Integer id) {
    // Fetch the recruiter profile by its ID
    return recruiterProfileRepository.findById(id);
  }// end of getOne method

  public RecruiterProfile addNew(RecruiterProfile recruiterProfile) {
    return recruiterProfileRepository.save(recruiterProfile);
  }

  public RecruiterProfile getRecruiterProfile() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (! (authentication instanceof AnonymousAuthenticationToken)) {
      String userName = authentication.getName();
      Users users = usersRepository.findByEmail(userName)
                                   .orElseThrow(() -> new UsernameNotFoundException("User Not Found!"));
      Optional<RecruiterProfile> recruiterProfile = getOne(users.getUserId());
      return recruiterProfile.orElseThrow(() -> new UsernameNotFoundException("User Not Found!"));
    } else {
      return null;
    }// end of if/else
  }// end of getRecruiterProfile method

}// end of class RecruiterProfileService
