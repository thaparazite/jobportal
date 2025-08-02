package com.sketysoft.jobportal.services;

import com.sketysoft.jobportal.entity.UsersType;
import com.sketysoft.jobportal.repository.UsersTypeRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class UsersTypeService {

  private final UsersTypeRepository usersTypeRepository;

  public List<UsersType> getAll() {
    // Fetch all user types from the repository
    return usersTypeRepository.findAll();
  }// end of getAllUsersTypes method

}// end of UsersTypeService class
