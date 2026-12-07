package org.example.vintagerecords.dao;

import org.example.vintagerecords.model.Media;

import java.sql.SQLException;
import java.util.List;

public class Dao implements MetodosDao{

    @Override
    public List<Media> listarTodo() throws SQLException {
        return List.of();
    }

    @Override
    public void instertar(Media item) throws SQLException {

    }

    @Override
    public void actualizar(Media item) throws SQLException {

    }

    @Override
    public void eliminar(int id) throws SQLException {

    }
}
