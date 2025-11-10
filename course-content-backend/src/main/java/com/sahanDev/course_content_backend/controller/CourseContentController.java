package com.sahanDev.course_content_backend.controller;

import com.sahanDev.course_content_backend.model.CourseContent;
import com.sahanDev.course_content_backend.service.CourseContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.List;

@RestController
@RequestMapping("/api/content")
public class CourseContentController {

    @Autowired
    private CourseContentService service;

    // Upload a file
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        String fileType = file.getContentType();

        if (!List.of("application/pdf", "video/mp4", "image/jpeg", "image/png").contains(fileType)) {
            return ResponseEntity.badRequest().body("Invalid file type. Only PDF, MP4, JPG, PNG allowed.");
        }

        if (file.getSize() > 50 * 1024 * 1024) { // 50MB limit
            return ResponseEntity.badRequest().body("File too large. Maximum allowed size is 50MB.");
        }

        CourseContent savedFile = service.saveFile(file);
        return ResponseEntity.ok(savedFile);
    }

    // Get all uploaded file metadata
    @GetMapping
    public List<CourseContent> getAllFiles() {
        return service.getAllFiles();
    }

    // Download a file by ID
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) throws MalformedURLException {
        Resource resource = service.getFile(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}