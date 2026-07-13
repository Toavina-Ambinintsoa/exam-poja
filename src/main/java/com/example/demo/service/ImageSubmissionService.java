package com.example.demo.service;

import com.example.demo.entity.ImageSubmission;
import com.example.demo.repository.ImageSubmissionRepository;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@AllArgsConstructor
public class ImageSubmissionService {

  private ImageSubmissionRepository repository;

  public UUID submit(MultipartFile file, String folder, String email) {

    validate(file);

    UUID id = UUID.randomUUID();

    ImageSubmission submission = new ImageSubmission();
    submission.setId(id);
    submission.setNamefolder(folder);
    submission.setEmail(email);

    repository.save(submission);

    return id;
  }

  private void validate(MultipartFile file) {

    String type = file.getContentType();

    if (!"image/png".equals(type) && !"image/jpeg".equals(type)) {
      throw new IllegalArgumentException("Only png and jpeg are accepted.");
    }
  }
}
