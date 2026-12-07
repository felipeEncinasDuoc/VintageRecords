package org.example.vintagerecords.dao;

import org.example.vintagerecords.model.Media;

import java.sql.SQLException;
import java.util.List;

public interface MetodosDao {
    List<Media> listarTodo() throws SQLException;
    void instertar(Media item) throws SQLException;
    void actualizar(Media item) throws SQLException;
    void eliminar(int id) throws SQLException;
}
