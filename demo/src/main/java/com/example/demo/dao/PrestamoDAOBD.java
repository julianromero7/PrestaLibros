package com.example.demo.dao;

import com.example.demo.modelo.Material;
import com.example.demo.modelo.Prestamo;
import com.example.demo.modelo.Socio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;

public class PrestamoDAOBD implements PrestamoDAO {

    @Override
    public boolean insertar(Prestamo p) throws SQLException {
        String sql = "INSERT INTO prestamo (id_socio, id_material, fecha_prestamo, "
                + "fecha_devolucion) VALUES (?,?,?,?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getSocio().getId());
            ps.setInt(2, p.getMaterial().getId());
            ps.setDate(3, Date.valueOf(p.getFechaPrestamo()));
            if (p.getFechaDevolucion() == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(p.getFechaDevolucion()));
            }
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        p.setId(claves.getInt(1));
                    }
                }
            }
            return filas > 0;
        }
    }

    @Override
    public Prestamo buscarActivoPorMaterial(Material material) throws SQLException {
        String sql = "SELECT p.id, p.fecha_prestamo, s.id AS id_socio, s.nombre, s.rut, s.correo "
                + "FROM prestamo p JOIN socio s ON s.id = p.id_socio "
                + "WHERE p.id_material = ? AND p.fecha_devolucion IS NULL";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, material.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Socio socio = new Socio(rs.getInt("id_socio"), rs.getString("nombre"),
                            rs.getString("rut"), rs.getString("correo"));
                    return new Prestamo(rs.getInt("id"), socio, material,
                            rs.getDate("fecha_prestamo").toLocalDate(), null);
                }
            }
        }
        return null;
    }

    @Override
    public boolean registrarDevolucion(int idPrestamo, LocalDate fecha) throws SQLException {
        String sql = "UPDATE prestamo SET fecha_devolucion = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            ps.setInt(2, idPrestamo);
            return ps.executeUpdate() > 0;
        }
    }
}