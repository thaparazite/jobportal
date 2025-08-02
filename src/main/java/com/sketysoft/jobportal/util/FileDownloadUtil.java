package com.sketysoft.jobportal.util;


import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileDownloadUtil {

  private Path foudFile;

  public Resource getFileAsResource(String downloadDir, String fileName) throws IOException {
    Path path = Paths.get(downloadDir);
    Files.list(path).forEach(file -> {
      if (file.getFileName().toString().equals(fileName)) {
        foudFile = file;
      }
    });

    if (foudFile != null) {
      return new UrlResource(foudFile.toUri());
    }

    return null;
  }

}// end of FileDownloadUtil class
