package com.ues.parcial3.web;

import com.ues.parcial3.exception.FileNotFoundException;
import com.ues.parcial3.exception.FileNotProcessedException;
import com.ues.parcial3.exception.FileReadException;
import com.ues.parcial3.exception.InvalidFileTypeException;
import com.ues.parcial3.web.dto.ApiError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(InvalidFileTypeException.class)
    public ResponseEntity<ApiError> handleInvalidFileType(InvalidFileTypeException exception) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_FILE_TYPE", exception.getMessage());
    }

    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(FileNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND, "NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler(FileNotProcessedException.class)
    public ResponseEntity<ApiError> handleNotProcessed(FileNotProcessedException exception) {
        return error(HttpStatus.CONFLICT, "NOT_PROCESSED", exception.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiError> handleUploadTooLarge(MaxUploadSizeExceededException exception) {
        return error(HttpStatus.PAYLOAD_TOO_LARGE, "FILE_TOO_LARGE", "El archivo supera el tamaño máximo permitido.");
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MissingServletRequestPartException.class})
    public ResponseEntity<ApiError> handleMissingUploadPart(Exception exception) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Se requiere el campo multipart 'file'.");
    }

    @ExceptionHandler(FileReadException.class)
    public ResponseEntity<ApiError> handleFileRead(FileReadException exception) {
        LOGGER.error("No fue posible leer el archivo enviado.", exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Ocurrió un error interno.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception exception) {
        LOGGER.error("Error inesperado al procesar la solicitud.", exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Ocurrió un error interno.");
    }

    private static ResponseEntity<ApiError> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ApiError(code, message));
    }
}
