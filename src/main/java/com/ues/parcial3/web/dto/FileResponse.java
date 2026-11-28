package com.ues.parcial3.web.dto;

import com.ues.parcial3.domain.FileRecord;
import com.ues.parcial3.domain.FileStatus;
import java.time.LocalDateTime;

public record FileResponse(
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

    public static FileResponse from(FileRecord file) {
        return new FileResponse(
                file.id(),
                file.originalName(),
                file.inputS3Key(),
                file.outputS3Key(),
                file.sizeBytes(),
                file.mimeType(),
                file.uploadDate(),
                file.status(),
                file.width(),
                file.height(),
                file.pageCount(),
                file.wordCount(),
                file.sha256Hash(),
                file.azureHash(),
                file.errorMessage(),
                file.updatedAt());
    }
}
