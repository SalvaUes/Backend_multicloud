package com.ues.parcial3.exception;

public class InvalidFileTypeException extends RuntimeException {

    public InvalidFileTypeException() {
        super("Solo se permiten archivos PNG o PDF.");
    }
}
