package com.mits.student_placment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mits.student_placment.model.student;

public interface StudentRepository extends JpaRepository<student, Long> {

    boolean existsByEmail(String email);

    boolean existsByRollNumber(String rollNumber);

    student findByEmail(String email);
}