package com.example.demo.repository;

import com.example.demo.dao.MaterialDAO;
import com.example.demo.dao.PrestamoDAO;
import com.example.demo.modelo.Material;
import com.example.demo.modelo.MaterialNoDisponibleException;
import com.example.demo.modelo.Prestamo;
import com.example.demo.modelo.Socio;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PrestamoRepository {
    public static final int DIAS_PLAZO = 7;

    private final PrestamoDAO prestamoDao;
    private final MaterialDAO materialDao;

    public PrestamoRepository(PrestamoDAO prestamoDao, MaterialDAO materialDao) {
        this.prestamoDao = prestamoDao;
        this.materialDao = materialDao;
    }

    public void prestar(Material material, Socio socio)
            throws SQLException, MaterialNoDisponibleException {
        material.prestar();
        materialDao.actualizar(material);
        prestamoDao.insertar(new Prestamo(0, socio, material, LocalDate.now(), null));
    }

    public double devolver(Material material) throws SQLException {
        Prestamo prestamo = prestamoDao.buscarActivoPorMaterial(material);
        if (prestamo == null) {
            throw new IllegalStateException("Este material no tiene un préstamo activo.");
        }
        LocalDate hoy = LocalDate.now();
        LocalDate vencimiento = prestamo.getFechaPrestamo().plusDays(DIAS_PLAZO);
        long diasAtraso = Math.max(0, ChronoUnit.DAYS.between(vencimiento, hoy));

        material.devolver();
        materialDao.actualizar(material);
        prestamoDao.registrarDevolucion(prestamo.getId(), hoy);
        return material.calcularMulta((int) diasAtraso);
    }
}