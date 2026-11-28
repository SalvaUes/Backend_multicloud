package com.ues.parcial3.exception;

public class FileNotFoundException extends RuntimeException {

    public FileNotFoundException(Integer id) {
        super("No se encontró el archivo con id " + id + ".");
    }
}
