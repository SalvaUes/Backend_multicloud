package com.ues.parcial3.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ues.parcial3.exception.InvalidFileTypeException;
import org.junit.jupiter.api.Test;

class FileMagicValidatorTest {

    private final FileMagicValidator validator = new FileMagicValidator();

    @Test
    void detectsPngByMagicBytes() {
        assertThat(validator.detectMimeType(new byte[] {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
        })).isEqualTo("image/png");
    }

    @Test
    void detectsPdfByMagicBytes() {
        assertThat(validator.detectMimeType(new byte[] {0x25, 0x50, 0x44, 0x46, 0x2D}))
                .isEqualTo("application/pdf");
    }

    @Test
    void rejectsFileWithUnrecognizedMagicBytes() {
        assertThatThrownBy(() -> validator.detectMimeType("%PDFX".getBytes()))
                .isInstanceOf(InvalidFileTypeException.class);
    }

    @Test
    void rejectsEmptyFile() {
        assertThatThrownBy(() -> validator.detectMimeType(new byte[0]))
                .isInstanceOf(InvalidFileTypeException.class);
    }
}
