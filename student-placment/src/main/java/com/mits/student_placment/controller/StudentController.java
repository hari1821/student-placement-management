package com.mits.student_placment.controller;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mits.student_placment.dto.LoginRequest;
import com.mits.student_placment.dto.StudentRegistrationRequest;
import com.mits.student_placment.dto.StudentResponse;
import com.mits.student_placment.service.StudentService;
import com.mits.student_placment.dto.StudentProfileRequest;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Register student
    @PostMapping("/register")
    public StudentResponse registerStudent(
            @RequestBody StudentRegistrationRequest request) {

        return studentService.registerStudent(request);
    }

    // Student login
    @PostMapping("/login")
    public ResponseEntity<?> loginStudent(
            @RequestBody LoginRequest request,
            HttpSession session) {

        StudentResponse student = studentService.loginStudent(
            request.getEmail(),
            request.getPassword()
        );

        if (student == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(java.util.Map.of(
                        "message", "Invalid email or password"
                    ));
        }

        session.setAttribute("studentId", student.getId());

        return ResponseEntity.ok(student);
    }

    // Get logged-in student profile
    @GetMapping("/me")
    public ResponseEntity<?> getLoggedInStudent(HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(java.util.Map.of("message", "Please login first"));
        }

        StudentResponse student = studentService.getStudentById(studentId);

        if (student == null) {
            session.invalidate();

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(java.util.Map.of("message", "Student not found"));
        }

        return ResponseEntity.ok(student);
    }

    // Logout
    @PostMapping("/logout")
    public ResponseEntity<?> logoutStudent(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
            java.util.Map.of("message", "Logged out successfully")
        );
    }

    // Get all students
    @GetMapping
    public List<StudentResponse> getAllStudents() {

        return studentService.getAllStudents();
    }
    @PutMapping("/me")
public ResponseEntity<?> updateProfile(
        @RequestBody StudentProfileRequest request,
        HttpSession session) {

    Long studentId = (Long) session.getAttribute("studentId");

    if (studentId == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(java.util.Map.of(
                    "message", "Please login first"
                ));
    }

    StudentResponse updatedStudent =
            studentService.updateStudentProfile(studentId, request);

    return ResponseEntity.ok(updatedStudent);
}
}