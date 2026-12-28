package com.mits.student_placment.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mits.student_placment.model.student;
import com.mits.student_placment.repository.StudentRepository;
import com.mits.student_placment.dto.StudentProfileRequest;
import com.mits.student_placment.dto.StudentRegistrationRequest;
import com.mits.student_placment.dto.StudentResponse;
import com.mits.student_placment.dto.StudentProfileRequest;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                          PasswordEncoder passwordEncoder) {

        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register student
    public StudentResponse registerStudent(StudentRegistrationRequest request) {

        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }

        if (studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new RuntimeException("Roll number already registered!");
        }

        student student = new student();

        student.setFullName(request.getFullName());
        student.setRollNumber(request.getRollNumber());
        student.setEmail(request.getEmail());
        student.setPhone(request.getPhone());
        student.setDepartment(request.getDepartment());
        student.setGraduationYear(request.getGraduationYear());

        student.setPasswordHash(
            passwordEncoder.encode(request.getPassword())
        );

        student savedStudent = studentRepository.save(student);

        return convertToResponse(savedStudent);
    }
    public StudentResponse updateStudentProfile(
        Long id, StudentProfileRequest request) {

    student student = studentRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Student not found"));

    student.setPhone(request.getPhone());
    student.setDepartment(request.getDepartment());
    student.setGraduationYear(request.getGraduationYear());
    student.setCgpa(request.getCgpa());
    student.setBacklogs(request.getBacklogs());
    student.setSkills(request.getSkills());
    student.setLinkedinUrl(request.getLinkedinUrl());
    student.setGithubUrl(request.getGithubUrl());
    student.setResumeUrl(request.getResumeUrl());

    student updatedStudent = studentRepository.save(student);

    return convertToResponse(updatedStudent);
}

    // Student login verification
    public StudentResponse loginStudent(String email, String password) {

        student student = studentRepository.findByEmail(email);

        if (student == null) {
            return null;
        }

        boolean passwordMatches = passwordEncoder.matches(
            password,
            student.getPasswordHash()
        );

        if (!passwordMatches) {
            return null;
        }

        return convertToResponse(student);
    }

    // Get all students
    public List<StudentResponse> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get student by ID
    public StudentResponse getStudentById(Long id) {

        return studentRepository.findById(id)
                .map(this::convertToResponse)
                .orElse(null);
    }

    // Convert Student to safe response
    private StudentResponse convertToResponse(student student) {

    return new StudentResponse(
        student.getId(),
        student.getFullName(),
        student.getRollNumber(),
        student.getEmail(),
        student.getDepartment(),
        student.getPhone(),
        student.getGraduationYear(),
        student.getCgpa(),
        student.getBacklogs(),
        student.getSkills(),
        student.getLinkedinUrl(),
        student.getGithubUrl(),
        student.getResumeUrl()
    );
}
}