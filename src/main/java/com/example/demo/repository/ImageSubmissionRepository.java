package com.example.demo.repository;

import com.example.demo.entity.ImageSubmission;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImageSubmissionRepository extends JpaRepository<ImageSubmission, UUID> {

  @Override
  List<ImageSubmission> findAll();
}
