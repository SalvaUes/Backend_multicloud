package com.ues.parcial3.web;

import com.ues.parcial3.domain.DownloadedFile;
import com.ues.parcial3.domain.FileRecord;
import com.ues.parcial3.exception.FileReadException;
import com.ues.parcial3.service.FileService;
import com.ues.parcial3.web.dto.FileResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/api/archivos")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public ResponseEntity<FileResponse> upload(@RequestParam("file") MultipartFile file) {
        try {
            FileRecord created = fileService.uploadFile(file.getOriginalFilename(), file.getBytes());
            return ResponseEntity.status(201).body(FileResponse.from(created));
        } catch (IOException exception) {
            throw new FileReadException(exception);
        }
    }

    @GetMapping
    public List<FileResponse> list() {
        return fileService.listFiles().stream().map(FileResponse::from).toList();
    }

    @GetMapping("/{id}")
    public FileResponse getById(@PathVariable Integer id) {
        return FileResponse.from(fileService.getFile(id));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<StreamingResponseBody> download(@PathVariable Integer id) {
        DownloadedFile downloadedFile = fileService.downloadFile(id);
        StreamingResponseBody responseBody = outputStream -> {
            try (var inputStream = downloadedFile.content()) {
                inputStream.transferTo(outputStream);
            }
        };
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(downloadedFile.file().originalName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(downloadedFile.file().mimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(responseBody);
    }
}
