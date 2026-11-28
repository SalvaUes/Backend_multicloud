package com.ues.parcial3.service;

import com.ues.parcial3.domain.DownloadedFile;
import com.ues.parcial3.domain.FileRecord;
import com.ues.parcial3.domain.FileStatus;
import com.ues.parcial3.exception.FileNotFoundException;
import com.ues.parcial3.exception.FileNotProcessedException;
import com.ues.parcial3.repository.FileRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class FileServiceImpl implements FileService {

    private final FileRepository fileRepository;
    private final ObjectStorageService objectStorageService;
    private final FileMagicValidator magicValidator;

    public FileServiceImpl(
            FileRepository fileRepository,
            ObjectStorageService objectStorageService,
            FileMagicValidator magicValidator) {
        this.fileRepository = fileRepository;
        this.objectStorageService = objectStorageService;
        this.magicValidator = magicValidator;
    }

    @Override
    public FileRecord uploadFile(String originalName, byte[] content) {
        String mimeType = magicValidator.detectMimeType(content);
        String safeName = sanitizeFileName(originalName);
        String key = "uploads/" + UUID.randomUUID() + "/" + safeName;
        objectStorageService.upload(key, mimeType, content);

        FileRecord newFile = new FileRecord(
                null,
                originalName == null ? safeName : originalName,
                key,
                null,
                (long) content.length,
                mimeType,
                null,
                FileStatus.SUBIDO,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
        return fileRepository.insert(newFile);
    }

    @Override
    public List<FileRecord> listFiles() {
        return fileRepository.findAll();
    }

    @Override
    public FileRecord getFile(Integer id) {
        return findFile(id);
    }

    @Override
    public DownloadedFile downloadFile(Integer id) {
        FileRecord file = findFile(id);
        if ((file.status() != FileStatus.PROCESADO && file.status() != FileStatus.RESPALDADO_AZURE)
                || file.outputS3Key() == null) {
            throw new FileNotProcessedException(id);
        }
        return new DownloadedFile(file, objectStorageService.download(file.outputS3Key()));
    }

    private FileRecord findFile(Integer id) {
        return fileRepository.findById(id).orElseThrow(() -> new FileNotFoundException(id));
    }

    private static String sanitizeFileName(String originalName) {
        String name = originalName == null ? "" : originalName;
        int lastSeparator = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        if (lastSeparator >= 0) {
            name = name.substring(lastSeparator + 1);
        }
        StringBuilder sanitized = new StringBuilder();
        name.codePoints()
                .filter(codePoint -> !Character.isISOControl(codePoint))
                .forEach(sanitized::appendCodePoint);
        String result = sanitized.toString().trim();
        return result.isEmpty() ? "upload" : result;
    }
}
