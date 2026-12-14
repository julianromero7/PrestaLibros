package com.example.demo.dao;

import com.example.demo.modelo.Socio;
import java.sql.SQLException;
import java.util.List;

public interface SocioDAO {
    List<Socio> listar() throws SQLException;
}