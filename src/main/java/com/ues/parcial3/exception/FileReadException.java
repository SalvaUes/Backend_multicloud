package com.ues.parcial3.exception;

public class FileReadException extends RuntimeException {

    public FileReadException(Throwable cause) {
        super("No fue posible leer el archivo enviado.", cause);
    }
}
