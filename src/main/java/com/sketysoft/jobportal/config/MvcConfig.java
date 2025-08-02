package com.sketysoft.jobportal.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * This configuration will map requests for /photos
 * to serve files from a directory on our file system.
 */

@Configuration
public class MvcConfig implements WebMvcConfigurer {

  private static final String UPLOAD_DIR = "photos";

  /**
   * Override the default implemntation to set up a
   * custom resource handler
   */
  @Override
  public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
    exposeDirectory(registry);
  }// end of addResourceHandlers method

  private void exposeDirectory(ResourceHandlerRegistry registry) {

    Path uploadDirPath = Paths.get(MvcConfig.UPLOAD_DIR);// Get the upload directory as a Path object

    /*
     * Maps requests for /photos/** to the file system location which is the
     * absolute path of the upload directory.
     * The ** will match any subdirectories and files within the upload directory.
     */

    registry.addResourceHandler("/" + MvcConfig.UPLOAD_DIR + "/**")
            .addResourceLocations("file:" + uploadDirPath.toAbsolutePath() + "/");

  }// end of exposeDirecory method

}// end of MvcConfig class
