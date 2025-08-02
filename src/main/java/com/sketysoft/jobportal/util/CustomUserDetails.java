package com.sketysoft.jobportal.util;


import com.sketysoft.jobportal.entity.Users;
import com.sketysoft.jobportal.entity.UsersType;
import lombok.AllArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@AllArgsConstructor
public class CustomUserDetails implements UserDetails {

  private final Users users;

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    UsersType userType = users.getUserTypeId();
    List<GrantedAuthority> authorities = new ArrayList<>();
    if (userType != null) {
      authorities.add(userType::getUserTypeName);
    }
    return authorities;
  }

  @Override
  public String getPassword() {
    return users.getPassword();
  }

  @Override
  public String getUsername() {
    return users.getEmail();
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return true;
  }

}
