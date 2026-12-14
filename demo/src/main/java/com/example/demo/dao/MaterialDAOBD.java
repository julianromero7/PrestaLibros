package com.example.demo.dao;

import com.example.demo.modelo.Dvd;
import com.example.demo.modelo.Libro;
import com.example.demo.modelo.Material;
import com.example.demo.modelo.Revista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MaterialDAOBD implements MaterialDAO {

    @Override
    public List<Material> listar() throws SQLException {
        List<Material> lista = new ArrayList<>();
        String sql = "SELECT * FROM material";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public Material buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM material WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean insertar(Material material) throws SQLException {
        String sql = "INSERT INTO material (titulo, anio, tipo, disponible, autor, "
                + "paginas, numero, mes, duracion_minutos) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(ps, material);
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        material.setId(claves.getInt(1));
                    }
                }
            }
            return filas > 0;
        }
    }

    @Override
    public boolean actualizar(Material material) throws SQLException {
        String sql = "UPDATE material SET titulo=?, anio=?, tipo=?, disponible=?, autor=?, "
                + "paginas=?, numero=?, mes=?, duracion_minutos=? WHERE id=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarParametros(ps, material);
            ps.setInt(10, material.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM material WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void asignarParametros(PreparedStatement ps, Material m) throws SQLException {
        ps.setString(1, m.getTitulo());
        ps.setInt(2, m.getAnio());
        ps.setBoolean(4, m.isDisponible());
        ps.setNull(5, Types.VARCHAR);
        ps.setNull(6, Types.INTEGER);
        ps.setNull(7, Types.INTEGER);
        ps.setNull(8, Types.VARCHAR);
        ps.setNull(9, Types.INTEGER);

        if (m instanceof Libro l) {
            ps.setString(3, "LIBRO");
            ps.setString(5, l.getAutor());
            ps.setInt(6, l.getPaginas());
        } else if (m instanceof Revista r) {
            ps.setString(3, "REVISTA");
            ps.setInt(7, r.getNumero());
            ps.setString(8, r.getMes());
        } else if (m instanceof Dvd d) {
            ps.setString(3, "DVD");
            ps.setInt(9, d.getDuracionMinutos());
        }
    }

    private Material mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String titulo = rs.getString("titulo");
        int anio = rs.getInt("anio");
        boolean disponible = rs.getBoolean("disponible");
        String tipo = rs.getString("tipo");

        switch (tipo) {
            case "LIBRO":
                return new Libro(id, titulo, anio, disponible,
                        rs.getString("autor"), rs.getInt("paginas"));
            case "REVISTA":
                return new Revista(id, titulo, anio, disponible,
                        rs.getInt("numero"), rs.getString("mes"));
            case "DVD":
                return new Dvd(id, titulo, anio, disponible,
                        rs.getInt("duracion_minutos"));
            default:
                throw new SQLException("Tipo de material desconocido: " + tipo);
        }
    }
}
