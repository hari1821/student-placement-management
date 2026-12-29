package com.mits.student_placment.repository;

import com.mits.student_placment.model.PlacementApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlacementApplicationRepository
        extends JpaRepository<PlacementApplication, Long> {

    boolean existsByStudent_IdAndPlacementDrive_Id(
            Long studentId, Long driveId);

    List<PlacementApplication> findByStudent_IdOrderByApplicationDateDesc(
            Long studentId);
            long countByStatus(
        com.mits.student_placment.model.ApplicationStatus status);
}