package com.nagrik360.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse {
    private boolean success = true;
    private String message;
    private Object data;
    private String timestamp = java.time.LocalDateTime.now().toString();
    
    // Ensure message is never null
    public String getMessage() {
        return message != null ? message : (success ? "Operation successful" : "Operation failed");
    }
}