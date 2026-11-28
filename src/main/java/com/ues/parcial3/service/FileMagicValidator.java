package com.ues.parcial3.service;

import com.ues.parcial3.exception.InvalidFileTypeException;
import org.springframework.stereotype.Component;

@Component
public class FileMagicValidator {

    private static final byte[] PNG_SIGNATURE = {
        (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };
    private static final byte[] PDF_SIGNATURE = {0x25, 0x50, 0x44, 0x46, 0x2D};

    public String detectMimeType(byte[] content) {
        if (startsWith(content, PNG_SIGNATURE)) {
            return "image/png";
        }
        if (startsWith(content, PDF_SIGNATURE)) {
            return "application/pdf";
        }
        throw new InvalidFileTypeException();
    }

    private static boolean startsWith(byte[] content, byte[] signature) {
        if (content == null || content.length < signature.length) {
            return false;
        }
        for (int index = 0; index < signature.length; index++) {
            if (content[index] != signature[index]) {
                return false;
            }
        }
        return true;
    }
}
