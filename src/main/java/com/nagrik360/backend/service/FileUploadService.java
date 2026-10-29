package com.nagrik360.backend.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface FileUploadService {
    String uploadFile(MultipartFile file, String folderPath) throws IOException;
    List<String> uploadMultipleFiles(MultipartFile[] files, String folderPath) throws IOException;
    Map<String, Object> uploadFileWithMetadata(MultipartFile file, String folderPath, Map<String, Object> options) throws IOException;
    boolean deleteFile(String publicId) throws Exception;
    String generateSecureUrl(String publicId, Map<String, Object> transformations);
    String generateThumbnailUrl(String publicId, int width, int height);
    String extractPublicIdFromUrl(String cloudinaryUrl);
}