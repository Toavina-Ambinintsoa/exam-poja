package com.example.demo.service.event;

import com.example.demo.endpoint.event.model.ImageSubmitted;
import com.example.demo.file.bucket.BucketComponent;
import com.example.demo.mail.Email;
import com.example.demo.mail.Mailer;
import jakarta.mail.internet.InternetAddress;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class ImageSubmittedService implements Consumer<ImageSubmitted> {

  private final BucketComponent bucketComponent;
  private final Mailer mailer;

  @Override
  @SneakyThrows
  public void accept(ImageSubmitted event) {
    log.info("Processing image submission {}", event.getSubmissionId());

    File original = bucketComponent.download(event.getBucketKey());
    File blackAndWhite = toBlackAndWhite(original, extension(event.getBucketKey()));

    String processedKey =
        event.getNamefolder() + "/black-and-white." + extension(event.getBucketKey());
    bucketComponent.upload(blackAndWhite, processedKey);

    sendEmail(event.getEmail(), processedKey);
  }

  @SneakyThrows
  private File toBlackAndWhite(File source, String extension) {
    BufferedImage original = ImageIO.read(source);
    BufferedImage grayscale =
        new BufferedImage(original.getWidth(), original.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
    grayscale.getGraphics().drawImage(original, 0, 0, null);

    File output = File.createTempFile("bw-", "." + extension);
    ImageIO.write(grayscale, extension, output);
    return output;
  }

  private String extension(String bucketKey) {
    return bucketKey.substring(bucketKey.lastIndexOf('.') + 1);
  }

  @SneakyThrows
  private void sendEmail(String to, String processedKey) {
    var link = bucketComponent.presign(processedKey, Duration.ofDays(7));
    mailer.accept(
        new Email(
            new InternetAddress(to),
            List.of(),
            List.of(),
            "Votre image en noir et blanc est prête",
            "Voici le lien vers votre image : <a href=\"" + link + "\">" + link + "</a>",
            List.of()));
  }
}
