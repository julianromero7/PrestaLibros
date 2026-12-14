package com.example.demo.modelo;

public interface Prestable {
    void prestar() throws MaterialNoDisponibleException;
    void devolver();
}