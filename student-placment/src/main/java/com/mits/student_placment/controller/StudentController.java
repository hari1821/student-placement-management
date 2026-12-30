package com.mits.student_placment.controller;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mits.student_placment.dto.LoginRequest;
import com.mits.student_placment.dto.StudentRegistrationRequest;
import com.mits.student_placment.dto.StudentResponse;
import com.mits.student_placment.dto.StudentProfileRequest;
import com.mits.student_placment.service.StudentService;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping("/register")
    public ResponseEntity<StudentResponse> registerStudent(
            @Valid @RequestBody StudentRegistrationRequest request) {

        StudentResponse student = studentService.registerStudent(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginStudent(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        StudentResponse student = studentService.loginStudent(
                request.getEmail(),
                request.getPassword()
        );

        if (student == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password"));
        }

        HttpSession oldSession = httpRequest.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession newSession = httpRequest.getSession(true);

        newSession.setAttribute("studentId", student.getId());

        return ResponseEntity.ok(student);
    }

    @GetMapping("/me")
    public ResponseEntity<?> getLoggedInStudent(HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        StudentResponse student = studentService.getStudentById(studentId);

        if (student == null) {
            session.invalidate();

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Student not found"));
        }

        return ResponseEntity.ok(student);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Student logged out successfully")
        );
    }

    @GetMapping
    public List<StudentResponse> getAllStudents() {

        return studentService.getAllStudents();
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(
            @Valid @RequestBody StudentProfileRequest request,
            HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        StudentResponse updatedStudent =
                studentService.updateStudentProfile(studentId, request);

        return ResponseEntity.ok(updatedStudent);
    }
}