package com.stayease.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@Profile("dev") // This service is only active in the "dev" profile
public class LocalStorageService implements StorageService {

    private final Path fileStorageLocation;
    private final String appBaseUrl; // Renamed from 'baseUrl' to 'appBaseUrl' for clarity
    private final String uploadUrlPath; // The URL path part, like "/uploads/"

    // Use @Value to inject from application.properties or application.yml
    public LocalStorageService(
        @Value("${file.upload-dir}") String uploadDir, // e.g., "uploads" or "/path/to/my/app/uploads"
        @Value("${app.base-url}") String appBaseUrl,   // e.g., "http://localhost:8080"
        @Value("${file.public-url-path:/uploads/}") String uploadUrlPath // The public URL path, e.g., "/uploads/"
    ) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.appBaseUrl = appBaseUrl;
        // Ensure uploadUrlPath has leading and trailing slashes for consistent URL construction
        this.uploadUrlPath = (uploadUrlPath.startsWith("/") ? "" : "/") +
                             uploadUrlPath +
                             (uploadUrlPath.endsWith("/") ? "" : "/");
        init(); // Call init method to create directory
    }

    private void init() {
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (IOException ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    @Override
    public String storeFile(MultipartFile file) throws IOException {
        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || originalFileName.contains("..")) {
            throw new IllegalArgumentException("Sorry! Filename contains invalid path sequence " + originalFileName);
        }

        String fileExtension = "";
        int dotIndex = originalFileName.lastIndexOf('.');
        if (dotIndex > 0) {
            fileExtension = originalFileName.substring(dotIndex);
        }

        String fileName = UUID.randomUUID().toString() + fileExtension;
        Path targetLocation = this.fileStorageLocation.resolve(fileName);

        Files.copy(file.getInputStream(), targetLocation, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        // Construct the full URL here, combining the app's base URL with the public upload path and the filename
        return appBaseUrl + uploadUrlPath + fileName;
    }

    @Override
    public void deleteFile(String fileUrl) throws IOException {
        // We need to reconstruct the local path from the full URL
        // First, check if the fileUrl actually belongs to this storage service's domain and path
        String expectedPrefix = appBaseUrl + uploadUrlPath;
        if (fileUrl == null || fileUrl.isEmpty() || !fileUrl.startsWith(expectedPrefix)) {
            // Not a file managed by this service (e.g., from an external CDN or different base URL)
            return;
        }

        String fileName = fileUrl.substring(expectedPrefix.length());
        Path filePath = this.fileStorageLocation.resolve(fileName).normalize();

        if (Files.exists(filePath)) {
            Files.delete(filePath);
        }
    }
}