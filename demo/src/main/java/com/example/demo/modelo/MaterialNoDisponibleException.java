package com.example.demo.modelo;

public class MaterialNoDisponibleException extends Exception {
    public MaterialNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}