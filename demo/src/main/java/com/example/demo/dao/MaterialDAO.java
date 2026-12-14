package com.example.demo.dao;

import com.example.demo.modelo.Material;
import java.sql.SQLException;
import java.util.List;

public interface MaterialDAO {
    List<Material> listar() throws SQLException;
    Material buscarPorId(int id) throws SQLException;
    boolean insertar(Material material) throws SQLException;
    boolean actualizar(Material material) throws SQLException;
    boolean eliminar(int id) throws SQLException;
}