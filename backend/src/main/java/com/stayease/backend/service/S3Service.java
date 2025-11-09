package com.stayease.backend.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetUrlRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@Profile("prod")
public class S3Service implements StorageService { 
    private final S3Client s3Client;

    @Value("${aws.s3.bucketName}")
    private String bucketName;

    @Value("${aws.s3.baseUrl}")
    private String baseUrl;

    private final Logger logger = LoggerFactory.getLogger(S3Service.class);

    @Override 
    public String storeFile(MultipartFile file) throws IOException {
        logger.info("Attempting to upload file: {}", file.getOriginalFilename());

        String fileName = file.getOriginalFilename();

        // Handle empty file name as a specific case
        if (fileName == null || fileName.isEmpty()) {
            logger.warn("Received empty file name. Returning default 'no-image.jpg' URL.");
            return "https://" + bucketName + ".s3.eu-north-1.amazonaws.com/no-image.jpg";
        }
        
        // Generate a unique file name to prevent collisions
        String uniqueFileName = System.currentTimeMillis() + "_" + fileName.replaceAll("\\s+", "_"); // Replace spaces for safer S3 keys

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(uniqueFileName) // Use the unique file name as the S3 key
                .contentType(file.getContentType())
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));

        // Return the accessible URL of the uploaded file
        String fileUrl = s3Client.utilities().getUrl(GetUrlRequest.builder()
                .bucket(bucketName)
                .key(uniqueFileName)
                .build()).toString();

        logger.info("File uploaded successfully. URL: {}", fileUrl);
        return fileUrl;
    }

    @Override // Implementing method from StorageService interface
    public void deleteFile(String fileUrl) throws IOException {
        if (fileUrl == null || fileUrl.isEmpty()) {
            logger.warn("Attempted to delete a null or empty file URL. Skipping deletion.");
            return;
        }

        try {
            String baseUrlPrefix = "https://" + bucketName + ".s3."; // Start of S3 URL
            
            // Find the region part, then ".amazonaws.com/"
            int regionEndIndex = fileUrl.indexOf(".amazonaws.com/");
            if (regionEndIndex == -1) {
                logger.warn("File URL '{}' does not appear to be a standard S3 URL for bucket '{}'. Skipping deletion.", fileUrl, bucketName);
                return;
            }
            
            String key = fileUrl.substring(regionEndIndex + ".amazonaws.com/".length());

            if (key.isEmpty()) {
                logger.warn("Could not extract S3 key from URL: {}. Skipping deletion.", fileUrl);
                return;
            }

            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.deleteObject(deleteObjectRequest);
            logger.info("File deleted successfully from S3: {}", fileUrl);
        } catch (Exception e) {
            logger.error("Error deleting file from S3 at URL '{}': {}", fileUrl, e.getMessage(), e);
            throw new IOException("Failed to delete file from S3: " + e.getMessage(), e);
        }
    }
}