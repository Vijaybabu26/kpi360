package com.kpi360.controller;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/uploads")
public class FileController {

    // ✅ Company Logo Loader
    @GetMapping("/company_logos/{filename:.+}")
    public ResponseEntity<Resource> getCompanyLogo(@PathVariable String filename) throws IOException {
        return getFileFromDirectory("uploads/company_logos/", filename);
    }

    // ✅ Employee Profile Photo Loader
    @GetMapping("/employee_profile_photo/{filename:.+}")
    public ResponseEntity<Resource> getEmployeePhoto(@PathVariable String filename) throws IOException {
        return getFileFromDirectory("uploads/employee_profile_photo/", filename);
    }

    // ✅ Common method to avoid duplicate code
    private ResponseEntity<Resource> getFileFromDirectory(String folderPath, String filename) throws IOException {
        Path file = Paths.get(folderPath).resolve(filename).normalize();

        Resource resource = new UrlResource(file.toUri());
        if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(file);
        if (contentType == null) {
            contentType = "application/octet-stream"; // fallback
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }
}
