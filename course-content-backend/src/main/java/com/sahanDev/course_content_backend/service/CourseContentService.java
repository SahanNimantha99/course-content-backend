package com.sahanDev.course_content_backend.service;

import com.sahanDev.course_content_backend.model.CourseContent;
import com.sahanDev.course_content_backend.repository.CourseContentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.List;


@Service
public class CourseContentService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Autowired
    private CourseContentRepository repository;

    // Save file to local storage and DB
    public CourseContent saveFile(MultipartFile file) throws IOException {
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        Path uploadPath = Paths.get(uploadDir);

        // Create uploads folder if it doesn't exist
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        CourseContent content = new CourseContent();
        content.setFileName(fileName);
        content.setFileType(file.getContentType());
        content.setFileSize(file.getSize());
        content.setFileUrl(filePath.toString());

        return repository.save(content);
    }

    // Get all uploaded files metadata
    public List<CourseContent> getAllFiles() {
        return repository.findAll();
    }

    // Get file resource for download
    public Resource getFile(Long id) throws MalformedURLException {
        CourseContent content = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found with id: " + id));

        return new UrlResource(Paths.get(content.getFileUrl()).toUri());
    }
}