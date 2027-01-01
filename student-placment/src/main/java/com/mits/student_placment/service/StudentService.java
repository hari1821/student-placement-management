package com.mits.student_placment.service;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mits.student_placment.model.student;
import com.mits.student_placment.repository.StudentRepository;
import com.mits.student_placment.dto.StudentProfileRequest;
import com.mits.student_placment.dto.StudentRegistrationRequest;
import com.mits.student_placment.dto.StudentResponse;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {

        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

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
            Long id,
            StudentProfileRequest request) {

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

        student updatedStudent = studentRepository.save(student);

        return convertToResponse(updatedStudent);
    }

    public void updateResumeUrl(Long id, String filename) {

        student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        student.setResumeUrl(filename);

        studentRepository.save(student);
    }

    public String getResumeUrl(Long id) {

        student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        return student.getResumeUrl();
    }

    public String getStudentName(Long id) {

        student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        return student.getFullName();
    }

    public Map<String, Object> getProfileCompletion(Long id) {

        student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        List<String> missingFields = new ArrayList<>();

        check(student.getFullName(), "Full name", missingFields);
        check(student.getPhone(), "Phone", missingFields);
        check(student.getDepartment(), "Department", missingFields);
        check(student.getGraduationYear(), "Graduation year", missingFields);
        check(student.getCgpa(), "CGPA", missingFields);
        check(student.getBacklogs(), "Backlogs", missingFields);
        check(student.getSkills(), "Skills", missingFields);
        check(student.getLinkedinUrl(), "LinkedIn URL", missingFields);
        check(student.getGithubUrl(), "GitHub URL", missingFields);
        check(student.getResumeUrl(), "Resume", missingFields);

        int totalFields = 10;
        int completedFields = totalFields - missingFields.size();

        int percentage = (completedFields * 100) / totalFields;

        return Map.of(
                "completionPercentage", percentage,
                "completedFields", completedFields,
                "totalFields", totalFields,
                "missingFields", missingFields
        );
    }

    private void check(
            Object value,
            String field,
            List<String> missingFields) {

        if (value == null ||
                (value instanceof String && ((String) value).isBlank())) {

            missingFields.add(field);
        }
    }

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

    public List<StudentResponse> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public StudentResponse getStudentById(Long id) {

        return studentRepository.findById(id)
                .map(this::convertToResponse)
                .orElse(null);
    }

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