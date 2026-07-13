package com.example.demo.endpoint.rest.controller.image;

import com.example.demo.entity.ImageSubmission;
import com.example.demo.file.bucket.BucketComponent;
import com.example.demo.repository.ImageSubmissionRepository;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@AllArgsConstructor
public class ImageController {

  private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png");

  private ImageSubmissionRepository imageSubmissionRepository;
  private BucketComponent bucketComponent;

  @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public ImageSubmission submit(
      @RequestParam("file") MultipartFile file, @RequestParam("email") String email) {
    validate(file);

    UUID id = UUID.randomUUID();
    String namefolder = id.toString();
    String extension = MediaType.IMAGE_PNG_VALUE.equals(file.getContentType()) ? "png" : "jpg";
    String bucketKey = namefolder + "/original." + extension;

    uploadToBucket(file, bucketKey);

    ImageSubmission submission = new ImageSubmission();
    submission.setId(id);
    submission.setNamefolder(namefolder);
    submission.setEmail(email);
    imageSubmissionRepository.save(submission);

    return submission;
  }

  @GetMapping("/images")
  public List<ImageSubmission> findAll() {
    return imageSubmissionRepository.findAll();
  }

  private void validate(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fichier vide ou manquant");
    }
    if (!ALLOWED_CONTENT_TYPES.contains(file.getContentType())) {
      throw new ResponseStatusException(
          HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Seuls les formats jpeg et png sont acceptés");
    }
  }

  private void uploadToBucket(MultipartFile file, String bucketKey) {
    try {
      File tempFile = File.createTempFile("upload-", "-" + file.getOriginalFilename());
      file.transferTo(tempFile);
      bucketComponent.upload(tempFile, bucketKey);
    } catch (IOException e) {
      throw new RuntimeException("Échec de l'upload S3", e);
    }
  }
}
