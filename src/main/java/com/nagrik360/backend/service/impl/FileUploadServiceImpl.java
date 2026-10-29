package com.nagrik360.backend.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.nagrik360.backend.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileUploadServiceImpl implements FileUploadService {

    private final Cloudinary cloudinary;

    @Value("${cloudinary.cloud.name}")
    private String cloudName;

    @Value("${cloudinary.api.key}")
    private String apiKey;

    @Value("${cloudinary.api.secret}")
    private String apiSecret;

    @Value("${cloudinary.upload-folder:nagrik360}")
    private String uploadFolder;

    @Value("${cloudinary.max-file-size:10485760}")
    private Long maxFileSize; // 10MB default

    @Value("${cloudinary.allowed-formats:image/jpeg,image/png,image/jpg,image/gif,video/mp4,video/avi,video/mov,application/pdf}")
    private String allowedFormats;

    @Override
    public String uploadFile(MultipartFile file, String folderPath) throws IOException {
        // Validate the file
        validateFile(file);

        // Prepare upload options
        Map<String, Object> uploadOptions = new HashMap<>();
        uploadOptions.put("folder", uploadFolder + "/" + folderPath);
        uploadOptions.put("resource_type", "auto"); // auto-detect type

        // Optimize settings based on file type
        String contentType = file.getContentType();
        if (contentType != null && contentType.startsWith("image/")) {
            // Optimize images
            uploadOptions.put("quality", "auto:good");
            uploadOptions.put("fetch_format", "auto");
            uploadOptions.put("transformation", "f_auto,q_auto");
        } else if (contentType != null && contentType.startsWith("video/")) {
            // Video optimization
            uploadOptions.put("resource_type", "video");
            uploadOptions.put("eager", Collections.singletonList(
                    Map.of("width", 640, "height", 360, "crop", "scale")
            ));
        } else if (contentType != null && contentType.equals("application/pdf")) {
            // PDF optimization
            uploadOptions.put("resource_type", "raw");
        }

        try {
            // Upload file to Cloudinary
            Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(), uploadOptions);

            // Extract secure URL
            String secureUrl = (String) uploadResult.get("secure_url");
            String publicId = (String) uploadResult.get("public_id");

            log.info("File uploaded successfully: {} -> {}", file.getOriginalFilename(), secureUrl);

            return secureUrl;

        } catch (Exception e) {
            log.error("Failed to upload file {}: {}", file.getOriginalFilename(), e.getMessage());
            throw new IOException("Failed to upload file: " + e.getMessage());
        }
    }

    @Override
    public List<String> uploadMultipleFiles(MultipartFile[] files, String folderPath) throws IOException {
        List<String> uploadedUrls = new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                String url = uploadFile(file, folderPath);
                uploadedUrls.add(url);
                log.debug("Successfully uploaded: {}", file.getOriginalFilename());
            } catch (IOException e) {
                log.warn("Failed to upload file {}: {}", file.getOriginalFilename(), e.getMessage());
                // Continue with other files
            }
        }

        if (uploadedUrls.isEmpty()) {
            throw new IOException("Failed to upload any files");
        }

        log.info("Uploaded {} out of {} files successfully", uploadedUrls.size(), files.length);
        return uploadedUrls;
    }

    @Override
    public Map<String, Object> uploadFileWithMetadata(MultipartFile file, String folderPath,
                                                      Map<String, Object> options) throws IOException {
        // Validate the file
        validateFile(file);

        // Merge custom options with default options
        Map<String, Object> uploadOptions = new HashMap<>(options);
        uploadOptions.put("folder", uploadFolder + "/" + folderPath);

        // Ensure resource_type is set
        if (!uploadOptions.containsKey("resource_type")) {
            uploadOptions.put("resource_type", "auto");
        }

        // Add file metadata to context
        String fileName = file.getOriginalFilename();
        long fileSize = file.getSize();
        String contentType = file.getContentType();

        String context = String.format("filename=%s|size=%d|type=%s",
                fileName != null ? fileName : "unknown",
                fileSize,
                contentType != null ? contentType : "unknown");

        uploadOptions.put("context", context);

        // Add tags for better organization
        List<String> tags = new ArrayList<>();
        tags.add("nagrik360");
        tags.add(folderPath.replace("/", "_"));
        if (contentType != null) {
            tags.add(contentType.split("/")[0]); // e.g., image, video, pdf
        }
        uploadOptions.put("tags", tags);

        try {
            // Upload file with metadata
            Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(), uploadOptions);

            // Extract and format response
            Map<String, Object> result = new HashMap<>();

            // Basic info
            result.put("url", uploadResult.get("secure_url"));
            result.put("publicId", uploadResult.get("public_id"));
            result.put("originalFilename", fileName);
            result.put("contentType", contentType);
            result.put("size", fileSize);

            // Cloudinary metadata
            result.put("format", uploadResult.get("format"));
            result.put("bytes", uploadResult.get("bytes"));
            result.put("createdAt", uploadResult.get("created_at"));

            // Image-specific metadata
            if (uploadResult.containsKey("width")) {
                result.put("width", uploadResult.get("width"));
            }
            if (uploadResult.containsKey("height")) {
                result.put("height", uploadResult.get("height"));
            }

            // Video-specific metadata
            if (uploadResult.containsKey("duration")) {
                result.put("duration", uploadResult.get("duration"));
            }
            if (uploadResult.containsKey("bit_rate")) {
                result.put("bitRate", uploadResult.get("bit_rate"));
            }

            // Folder info
            result.put("folder", uploadResult.get("folder"));
            result.put("path", uploadResult.get("path"));

            log.info("File uploaded with metadata: {}, Public ID: {}", fileName, result.get("publicId"));

            return result;

        } catch (Exception e) {
            log.error("Failed to upload file with metadata {}: {}", fileName, e.getMessage());
            throw new IOException("Failed to upload file with metadata: " + e.getMessage());
        }
    }

    @Override
    public boolean deleteFile(String publicId) throws Exception {
        if (publicId == null || publicId.trim().isEmpty()) {
            throw new IllegalArgumentException("Public ID cannot be null or empty");
        }

        try {
            // Delete file from Cloudinary
            Map<?, ?> result = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());

            String deletionResult = (String) result.get("result");
            boolean isDeleted = "ok".equals(deletionResult);

            if (isDeleted) {
                log.info("File deleted successfully: {}", publicId);
            } else {
                log.warn("File deletion failed for: {}, Result: {}", publicId, deletionResult);
            }

            return isDeleted;

        } catch (Exception e) {
            log.error("Error deleting file {}: {}", publicId, e.getMessage());
            throw new Exception("Failed to delete file: " + e.getMessage());
        }
    }

    @Override
    public String generateSecureUrl(String publicId, Map<String, Object> transformations) {
        if (publicId == null || publicId.trim().isEmpty()) {
            log.error("Public ID is required to generate URL");
            return null;
        }

        try {
            // Create transformation object
            com.cloudinary.Transformation transformation = new com.cloudinary.Transformation();

            // Apply transformations from the map
            if (transformations != null && !transformations.isEmpty()) {
                if (transformations.containsKey("width")) {
                    transformation.width((Integer) transformations.get("width"));
                }
                if (transformations.containsKey("height")) {
                    transformation.height((Integer) transformations.get("height"));
                }
                if (transformations.containsKey("crop")) {
                    transformation.crop((String) transformations.get("crop"));
                }
                if (transformations.containsKey("quality")) {
                    transformation.quality((Integer) transformations.get("quality"));
                }
                if (transformations.containsKey("gravity")) {
                    transformation.gravity((String) transformations.get("gravity"));
                }
                if (transformations.containsKey("radius")) {
                    transformation.radius((Integer) transformations.get("radius"));
                }
                if (transformations.containsKey("effect")) {
                    transformation.effect((String) transformations.get("effect"));
                }
                if (transformations.containsKey("format")) {
                    transformation.fetchFormat((String) transformations.get("format"));
                }
                if (transformations.containsKey("background")) {
                    transformation.background((String) transformations.get("background"));
                }
            }

            // Generate secure URL
            String secureUrl = cloudinary.url()
                    .transformation(transformation)
                    .secure(true)
                    .generate(publicId);

            log.debug("Generated secure URL for {}: {}", publicId, secureUrl);
            return secureUrl;

        } catch (Exception e) {
            log.error("Error generating secure URL for {}: {}", publicId, e.getMessage());
            return null;
        }
    }

    @Override
    public String generateThumbnailUrl(String publicId, int width, int height) {
        if (publicId == null || publicId.trim().isEmpty()) {
            log.error("Public ID is required to generate thumbnail");
            return null;
        }

        try {
            // Create thumbnail transformation
            com.cloudinary.Transformation transformation = new com.cloudinary.Transformation()
                    .width(width)
                    .height(height)
                    .crop("fill")
                    .gravity("auto") // Auto-crop based on image content
                    .quality(80) // Good quality for thumbnails
                    .fetchFormat("auto"); // Auto-select best format

            // Generate URL
            String thumbnailUrl = cloudinary.url()
                    .transformation(transformation)
                    .secure(true)
                    .generate(publicId);

            log.debug("Generated thumbnail URL for {}: {}", publicId, thumbnailUrl);
            return thumbnailUrl;

        } catch (Exception e) {
            log.error("Error generating thumbnail URL for {}: {}", publicId, e.getMessage());
            return null;
        }
    }

    @Override
    public String extractPublicIdFromUrl(String cloudinaryUrl) {
        if (cloudinaryUrl == null || cloudinaryUrl.trim().isEmpty()) {
            log.warn("URL is null or empty");
            return null;
        }

        try {
            String publicId = cloudinaryUrl;

            // Remove protocol and domain if present
            if (publicId.contains("res.cloudinary.com")) {
                // Find the part after /upload/
                int uploadIndex = publicId.indexOf("/upload/");
                if (uploadIndex != -1) {
                    publicId = publicId.substring(uploadIndex + 8);
                }
            }

            // Remove version prefix if exists (v1234567890/)
            if (publicId.startsWith("v")) {
                int slashIndex = publicId.indexOf('/');
                if (slashIndex != -1) {
                    publicId = publicId.substring(slashIndex + 1);
                }
            }

            // Remove file extension
            int dotIndex = publicId.lastIndexOf('.');
            if (dotIndex != -1) {
                publicId = publicId.substring(0, dotIndex);
            }

            // Remove any transformation parameters
            int slashBeforeTransIndex = publicId.lastIndexOf('/');
            if (slashBeforeTransIndex != -1) {
                String lastPart = publicId.substring(slashBeforeTransIndex + 1);
                if (lastPart.contains("c_") || lastPart.contains("w_") || lastPart.contains("h_") ||
                        lastPart.contains("q_") || lastPart.contains("f_")) {
                    publicId = publicId.substring(0, slashBeforeTransIndex);
                }
            }

            // Remove any query parameters
            int questionIndex = publicId.indexOf('?');
            if (questionIndex != -1) {
                publicId = publicId.substring(0, questionIndex);
            }

            log.debug("Extracted public ID {} from URL {}", publicId, cloudinaryUrl);
            return publicId;

        } catch (Exception e) {
            log.error("Error extracting public ID from URL {}: {}", cloudinaryUrl, e.getMessage());
            return null;
        }
    }

    /**
     * Validate file before upload
     */
    private void validateFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("File is empty or null");
        }

        // Check file size
        if (file.getSize() > maxFileSize) {
            double sizeInMB = maxFileSize / (1024.0 * 1024.0);
            throw new IOException(String.format("File size exceeds maximum limit of %.1f MB", sizeInMB));
        }

        // Check allowed formats
        String contentType = file.getContentType();
        if (contentType == null) {
            throw new IOException("Could not determine file type");
        }

        List<String> allowedFormatsList = Arrays.asList(allowedFormats.split(","));
        boolean isAllowed = allowedFormatsList.stream()
                .anyMatch(allowed -> {
                    // Handle wildcards like image/*
                    if (allowed.endsWith("/*")) {
                        String prefix = allowed.substring(0, allowed.length() - 2);
                        return contentType.startsWith(prefix);
                    }
                    return contentType.equals(allowed.trim());
                });

        if (!isAllowed) {
            throw new IOException(String.format(
                    "File format '%s' not allowed. Allowed formats: %s",
                    contentType, allowedFormats
            ));
        }

        // Check for malicious files (basic check)
        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null) {
            // Check for double extensions
            if (originalFilename.toLowerCase().endsWith(".exe") ||
                    originalFilename.toLowerCase().endsWith(".bat") ||
                    originalFilename.toLowerCase().endsWith(".sh") ||
                    originalFilename.toLowerCase().endsWith(".php") ||
                    originalFilename.toLowerCase().endsWith(".js")) {
                throw new IOException("Potentially unsafe file type");
            }

            // Check for null bytes in filename (common in attacks)
            if (originalFilename.contains("\0")) {
                throw new IOException("Invalid filename");
            }
        }
    }

    /**
     * Utility method to get file extension
     */
    public String getFileExtension(String fileName) {
        if (fileName == null) return "";
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex + 1).toLowerCase() : "";
    }

    /**
     * Utility method to generate unique folder path
     */
    public String generateUniqueFolderPath(String prefix) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = UUID.randomUUID().toString().substring(0, 8);
        return prefix + "/" + timestamp + "_" + random;
    }

    /**
     * Utility method to check if URL is a Cloudinary URL
     */
    public boolean isCloudinaryUrl(String url) {
        return url != null && url.contains("cloudinary.com");
    }

    /**
     * Upload file with automatic folder generation
     */
    public String uploadFileWithAutoFolder(MultipartFile file, String category) throws IOException {
        String folderPath = generateUniqueFolderPath(category);
        return uploadFile(file, folderPath);
    }

    /**
     * Get file info without uploading
     */
    public Map<String, Object> getFileInfo(MultipartFile file) {
        Map<String, Object> info = new HashMap<>();

        if (file != null) {
            info.put("originalFilename", file.getOriginalFilename());
            info.put("size", file.getSize());
            info.put("contentType", file.getContentType());
            info.put("extension", getFileExtension(file.getOriginalFilename()));
        }

        return info;
    }
}