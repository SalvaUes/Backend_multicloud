package com.ues.parcial3.web.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ues.parcial3.domain.FileRecord;
import com.ues.parcial3.domain.FileStatus;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class FileResponseTest {

    @Test
    void mapsEveryPublicFileFieldToResponse() {
        LocalDateTime uploadDate = LocalDateTime.of(2026, 1, 2, 3, 4);
        FileRecord file = new FileRecord(
                7,
                "scan.pdf",
                "uploads/id/scan.pdf",
                "processed/id/scan.pdf",
                123L,
                "application/pdf",
                uploadDate,
                FileStatus.PROCESADO,
                100,
                200,
                3,
                10,
                "sha",
                "azure",
                null,
                uploadDate);

        FileResponse response = FileResponse.from(file);

        assertThat(response).isEqualTo(new FileResponse(
                7,
                "scan.pdf",
                "uploads/id/scan.pdf",
                "processed/id/scan.pdf",
                123L,
                "application/pdf",
                uploadDate,
                FileStatus.PROCESADO,
                100,
                200,
                3,
                10,
                "sha",
                "azure",
                null,
                uploadDate));
    }
}
