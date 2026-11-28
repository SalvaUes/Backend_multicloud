package com.ues.parcial3.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ues.parcial3.domain.FileRecord;
import com.ues.parcial3.domain.FileStatus;
import com.ues.parcial3.exception.FileNotFoundException;
import com.ues.parcial3.repository.FileRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileServiceImplTest {

    @Mock
    private FileRepository fileRepository;
    @Mock
    private ObjectStorageService objectStorageService;

    private FileServiceImpl fileService;

    @BeforeEach
    void setUp() {
        fileService = new FileServiceImpl(fileRepository, objectStorageService, new FileMagicValidator());
    }

    @Test
    void listsFilesFromRepository() {
        FileRecord file = fileRecord(1);
        when(fileRepository.findAll()).thenReturn(List.of(file));

        assertThat(fileService.listFiles()).containsExactly(file);
        verify(fileRepository).findAll();
    }

    @Test
    void throwsNotFoundWhenFileDoesNotExist() {
        when(fileRepository.findById(42)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fileService.getFile(42))
                .isInstanceOf(FileNotFoundException.class);
    }

    private static FileRecord fileRecord(Integer id) {
        return new FileRecord(
                id,
                "document.pdf",
                "uploads/test/document.pdf",
                null,
                100L,
                "application/pdf",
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
    }
}
