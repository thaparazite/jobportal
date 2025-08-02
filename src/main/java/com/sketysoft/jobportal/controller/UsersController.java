package com.sketysoft.jobportal.controller;

import com.sketysoft.jobportal.entity.Users;
import com.sketysoft.jobportal.entity.UsersType;
import com.sketysoft.jobportal.services.UsersService;
import com.sketysoft.jobportal.services.UsersTypeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;
import java.util.Optional;

@Controller
@AllArgsConstructor
public class UsersController {

  private final UsersTypeService usersTypeService;
  // Inject the UsersService to handle user-related operations
  private final UsersService usersService;

  @GetMapping("/register")
  public String register(Model model) {
    List<UsersType> usersTypes = usersTypeService.getAll(); // Fetch all UsersType from the service
    model.addAttribute("getAllTypes", usersTypes);// Add the list of UsersType to the model
    model.addAttribute("user", new Users()); // Assuming you want to create a new Users object for the form
    // Return the name of the view to be rendered
    return "register"; // This should correspond to a view template named "register.html" or similar
  }// end of register method

  @PostMapping("/register/new")
  public String userRegistration(@Valid Users users, Model model) {
    Optional<Users> optionalUsers = usersService.getUserByEmail(users.getEmail());
    if (optionalUsers.isPresent()) {
      model.addAttribute("error", "Email already registered,try to login or register with other email.");
      List<UsersType> usersTypes = usersTypeService.getAll();
      model.addAttribute("getAllTypes", usersTypes);
      model.addAttribute("user", new Users());
      return "register";
    }
    usersService.addNewUser(users); // Save the new user using the UsersService
    return "redirect:/dashboard/"; // Redirect to dashboard after registration
  }// end of userRegistration method

  @GetMapping("/login")
  public String login() {
    // Add any necessary attributes to the model for the login view
    return "login"; // This should correspond to a view template named "login.html" or similar
  }// end of login method

  @GetMapping("/logout")
  public String logout(HttpServletRequest request, HttpServletResponse response) {
    // Invalidate the current session and clear the security context
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    // If the user is authenticated, log them out
    if (authentication != null) {
      new SecurityContextLogoutHandler().logout(request, response, authentication);
    }// end of if statement


    return "redirect:/";// Redirect to the home page after logout
  }// end of UsersController class

}