package com.ues.parcial3.exception;

public class FileNotProcessedException extends RuntimeException {

    public FileNotProcessedException(Integer id) {
        super("El archivo con id " + id + " aún no está procesado.");
    }
}
