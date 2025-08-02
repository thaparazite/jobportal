package com.sketysoft.jobportal.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

  // This method will handle requests to the root URL ("/")
  //@GetMapping("/")
  public String home() {
    // Return the name of the view to be rendered
    return "index"; // This should correspond to a view template named "home.html" or similar
  }// end of home method

}// end of HomeController class
