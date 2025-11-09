package com.stayease.backend.service;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Component
public interface StorageService {
    /**
     * Stores a given MultipartFile and returns its accessible URL.
     *
     * @param file The file to store.
     * @return The public URL where the file can be accessed.
     * @throws IOException If an error occurs during file storage.
     */
    String storeFile(MultipartFile file) throws IOException;

    /**
     * Deletes a file given its URL.
     *
     * @param fileUrl The URL of the file to delete.
     * @throws IOException If an error occurs during file deletion.
     */
    void deleteFile(String fileUrl) throws IOException;
}