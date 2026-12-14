package com.example.demo.repository;

import com.example.demo.dao.SocioDAO;
import com.example.demo.modelo.Socio;

import java.sql.SQLException;
import java.util.List;

public class SocioRepository {
    private final SocioDAO dao;

    public SocioRepository(SocioDAO dao) {
        this.dao = dao;
    }

    public List<Socio> listar() throws SQLException {
        return dao.listar();
    }
}