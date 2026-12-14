package com.example.demo.dao;

import com.example.demo.modelo.Material;
import com.example.demo.modelo.Prestamo;

import java.sql.SQLException;
import java.time.LocalDate;

public interface PrestamoDAO {
    boolean insertar(Prestamo prestamo) throws SQLException;
    Prestamo buscarActivoPorMaterial(Material material) throws SQLException;
    boolean registrarDevolucion(int idPrestamo, LocalDate fecha) throws SQLException;
}