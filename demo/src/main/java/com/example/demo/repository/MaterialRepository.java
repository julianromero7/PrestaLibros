package com.example.demo.repository;

import com.example.demo.dao.MaterialDAO;
import com.example.demo.modelo.Material;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MaterialRepository {
    private final MaterialDAO dao;

    public MaterialRepository(MaterialDAO dao) {
        this.dao = dao;
    }

    public List<Material> listar() throws SQLException {
        return dao.listar();
    }

    public Material buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    public boolean actualizar(Material material) throws SQLException {
        return dao.actualizar(material);
    }

    public boolean agregar(Material material) throws SQLException {
        return dao.insertar(material);
    }

    public boolean eliminar(int id) throws SQLException {
        return dao.eliminar(id);
    }

    public List<Material> buscar(String titulo) throws SQLException {
        List<Material> resultado = new ArrayList<>();
        for (Material m : dao.listar()) {
            if (m.getTitulo().toLowerCase().contains(titulo.toLowerCase())) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    public List<Material> buscar(String titulo, int anio) throws SQLException {
        List<Material> resultado = buscar(titulo);
        resultado.removeIf(m -> m.getAnio() != anio);
        return resultado;
    }
}
