package com.itsm.filerepo.security;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@Component
public class UploadValidation {

    private static final long DEFAULT_MAX_SIZE = 100 * 1024 * 1024; // 100MB
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf", "image/jpeg", "image/png", "image/gif",
            "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/plain", "text/csv", "application/zip");

    public void validate(MultipartFile file) {
        if (file.getSize() > DEFAULT_MAX_SIZE) {
            throw new IllegalArgumentException("File exceeds maximum size of 100MB");
        }
        if (file.getOriginalFilename() != null) {
            String sanitized = file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
            if (!sanitized.equals(file.getOriginalFilename())) {
                throw new IllegalArgumentException("Invalid characters in filename");
            }
        }
    }
}
