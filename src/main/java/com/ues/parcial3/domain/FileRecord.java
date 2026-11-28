package com.ues.parcial3.domain;

import java.time.LocalDateTime;

public record FileRecord(
        Integer id,
        String originalName,
        String inputS3Key,
        String outputS3Key,
        Long sizeBytes,
        String mimeType,
        LocalDateTime uploadDate,
        FileStatus status,
        Integer width,
        Integer height,
        Integer pageCount,
        Integer wordCount,
        String sha256Hash,
        String azureHash,
        String errorMessage,
        LocalDateTime updatedAt) {
}
