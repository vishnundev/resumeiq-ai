package com.resumeiq.config;

import com.resumeiq.exception.FileStorageException;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileStorageConfig {

    private static final Logger log = LoggerFactory.getLogger(FileStorageConfig.class);

    @Value("${app.file.upload-dir}")
    private String uploadDir;

    private Path uploadPath;

    @PostConstruct
    public void init() {
        uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadPath);
            log.info("Upload directory initialized: {}", uploadPath);
        } catch (IOException e) {
            throw new FileStorageException("Could not create upload directory: " + uploadPath, e);
        }
    }

    public Path getUploadPath() {
        return uploadPath;
    }

    public Path resolveResumeStoragePath(Long userId, Long resumeId) {
        Path storagePath = uploadPath.resolve(String.valueOf(userId)).resolve(String.valueOf(resumeId));
        try {
            Files.createDirectories(storagePath);
        } catch (IOException e) {
            throw new FileStorageException("Could not create resume storage directory: " + storagePath, e);
        }
        return storagePath;
    }
}
