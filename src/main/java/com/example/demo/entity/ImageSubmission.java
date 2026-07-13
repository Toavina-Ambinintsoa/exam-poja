package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImageSubmission {
  @Id private UUID id;
  private String namefolder;
  private String email;
  @CreationTimestamp private Instant createdAt;
}
