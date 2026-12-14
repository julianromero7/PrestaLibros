package com.example.demo.dao;

import com.example.demo.modelo.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioDAOBD implements SocioDAO {

    @Override
    public List<Socio> listar() throws SQLException {
        List<Socio> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, rut, correo FROM socio ORDER BY nombre";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Socio(rs.getInt("id"), rs.getString("nombre"),
                        rs.getString("rut"), rs.getString("correo")));
            }
        }
        return lista;
    }
}