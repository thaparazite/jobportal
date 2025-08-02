package com.sketysoft.jobportal.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class FileUploadUtil {

  public static void saveFile(String uploadDir, String fileName, MultipartFile multipartFile) throws IOException {
    // Get the upload directory as a Path object
    Path uploadPath = Paths.get(uploadDir);

    // Check if the upload directory exists, if not, create it
    if (! Files.exists(uploadPath)) {
      Files.createDirectories(uploadPath);
    }

    /*
     * Get the original file name from the multipart file and create a
     * stream to read the file's content.
     */
    try (InputStream inputStream = multipartFile.getInputStream()) {
      /*
       * "Resolve" the path to the upload directory and file name.
       * This combines the upload directory with the file name to create a full path.
       */
      Path resolvedPath = uploadPath.resolve(fileName);

      /*
       * Write the bites from the input stream to the resolved path with
       * StandardCopyOption.REPLACE_EXISTING to replace any existing file
       */
      Files.copy(inputStream, resolvedPath, StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException e) {// catch any IOException that occurs
      throw new IOException("Could not save image file: " + fileName, e);
    }// end of if statement

  }// end of saveFile method

}// end of FileUploadUtil class
