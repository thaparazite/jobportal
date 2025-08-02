package com.sketysoft.jobportal.services;

import com.sketysoft.jobportal.entity.Users;
import com.sketysoft.jobportal.repository.UsersRepository;
import com.sketysoft.jobportal.util.CustomUserDetails;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final UsersRepository usersRepository;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

    Users user = usersRepository.findByEmail(username)
                                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
    return new CustomUserDetails(user);
  }// end of loadUserByUsername method

}// end of CustomUserDetailsService class
