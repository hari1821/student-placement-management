package com.mits.student_placment.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeStorageService {

    private final Path storageLocation;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    public ResumeStorageService(
            @Value("${app.resume.upload-dir:uploads/resumes}")
            String uploadDirectory) {

        this.storageLocation = Paths.get(uploadDirectory)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(storageLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not create resume storage directory", e);
        }
    }

    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a resume");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Resume must not exceed 5 MB");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null ||
                !originalName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF resumes are allowed");
        }

        try {
            byte[] content = file.getBytes();

            if (content.length < 5 ||
                    content[0] != '%' ||
                    content[1] != 'P' ||
                    content[2] != 'D' ||
                    content[3] != 'F' ||
                    content[4] != '-') {

                throw new IllegalArgumentException("Invalid PDF file");
            }

            String filename = UUID.randomUUID() + ".pdf";

            Path destination = storageLocation.resolve(filename).normalize();

            if (!destination.startsWith(storageLocation)) {
                throw new IllegalArgumentException("Invalid file path");
            }

            Files.write(destination, content);

            return filename;

        } catch (IOException e) {
            throw new RuntimeException("Could not store resume", e);
        }
    }

    public Resource load(String filename) {

        try {
            Path file = storageLocation.resolve(filename).normalize();

            if (!file.startsWith(storageLocation)) {
                throw new IllegalArgumentException("Invalid filename");
            }

            Resource resource = new UrlResource(file.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("Resume file not found");
            }

            return resource;

        } catch (IOException e) {
            throw new RuntimeException("Could not read resume", e);
        }
    }

    public void delete(String filename) {

        if (filename == null || filename.isBlank()) {
            return;
        }

        try {
            Path file = storageLocation.resolve(filename).normalize();

            if (file.startsWith(storageLocation)) {
                Files.deleteIfExists(file);
            }

        } catch (IOException e) {
            throw new RuntimeException("Could not delete old resume", e);
        }
    }
}