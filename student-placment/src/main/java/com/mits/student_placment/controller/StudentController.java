package com.mits.student_placment.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.mits.student_placment.dto.LoginRequest;
import com.mits.student_placment.dto.StudentRegistrationRequest;
import com.mits.student_placment.dto.StudentResponse;
import com.mits.student_placment.dto.StudentProfileRequest;
import com.mits.student_placment.service.StudentService;
import com.mits.student_placment.service.ResumeStorageService;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final ResumeStorageService resumeStorageService;

    public StudentController(
            StudentService studentService,
            ResumeStorageService resumeStorageService) {

        this.studentService = studentService;
        this.resumeStorageService = resumeStorageService;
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

    // Upload or replace resume
    @PostMapping(
            value = "/me/resume",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> uploadResume(
            @RequestParam("file") MultipartFile file,
            HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        String oldFilename = studentService.getResumeUrl(studentId);

        String newFilename = resumeStorageService.store(file);

        studentService.updateResumeUrl(studentId, newFilename);

        if (oldFilename != null && !oldFilename.equals(newFilename)) {
            resumeStorageService.delete(oldFilename);
        }

        return ResponseEntity.ok(
                Map.of(
                        "message", "Resume uploaded successfully",
                        "filename", newFilename
                )
        );
    }

    // Student downloads own resume
    @GetMapping("/me/resume")
    public ResponseEntity<?> downloadOwnResume(HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        return downloadResume(studentId);
    }

    // Admin downloads a student's resume
    @GetMapping("/{id}/resume")
    public ResponseEntity<?> downloadStudentResume(
            @PathVariable Long id) {

        return downloadResume(id);
    }

    private ResponseEntity<?> downloadResume(Long studentId) {

        String filename = studentService.getResumeUrl(studentId);

        if (filename == null || filename.isBlank()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "No resume uploaded"));
        }

        Resource resource = resumeStorageService.load(filename);

        String safeName = filename.replaceAll("[^a-zA-Z0-9._-]", "_");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(safeName)
                                .build()
                                .toString()
                )
                .body(resource);
    }

    // Student profile completion
    @GetMapping("/me/profile-completion")
    public ResponseEntity<?> getProfileCompletion(HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        return ResponseEntity.ok(
                studentService.getProfileCompletion(studentId)
        );
    }
}