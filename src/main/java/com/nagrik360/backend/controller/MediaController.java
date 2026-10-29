package com.nagrik360.backend.controller;

import com.nagrik360.backend.dto.ApiResponse;
import com.nagrik360.backend.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/nagrik360/media")
@RequiredArgsConstructor
@Slf4j
public class MediaController {

    private final FileUploadService fileUploadService;

    @PostMapping("/upload/temp")
    public ResponseEntity<ApiResponse> uploadTemporaryFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "temp") String folder) {
        ApiResponse response = new ApiResponse();
        try {
            String fileUrl = fileUploadService.uploadFile(file, folder);

            Map<String, Object> data = new HashMap<>();
            data.put("url", fileUrl);
            data.put("fileName", file.getOriginalFilename());
            data.put("size", file.getSize());
            data.put("contentType", file.getContentType());

            response.setSuccess(true);
            response.setMessage("File uploaded successfully");
            response.setData(data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error uploading file: {}", e.getMessage());
            response.setSuccess(false);
            response.setMessage("Failed to upload file: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse> deleteFile(@RequestParam String url) {
        ApiResponse response = new ApiResponse();
        try {
            boolean deleted = fileUploadService.deleteFile(url);
            if (deleted) {
                response.setSuccess(true);
                response.setMessage("File deleted successfully");
            } else {
                response.setSuccess(false);
                response.setMessage("Failed to delete file");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error deleting file: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}