package com.mits.student_placment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mits.student_placment.model.PlacementDrive;

public interface PlacementDriveRepository
        extends JpaRepository<PlacementDrive, Long> {

    List<PlacementDrive> findByStatusIgnoreCase(String status);

    List<PlacementDrive> findByJobTitleContainingIgnoreCase(String jobTitle);
    long countByStatusIgnoreCase(String status);

}