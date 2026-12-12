package org.example.vintagerecords.dao;

import org.example.vintagerecords.model.Media;

import java.util.List;

public interface MetodosDao {

    List<Media> listarTodos() throws PersistenciaException;

    void insertar(Media media) throws PersistenciaException;

    void actualizar(Media media) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    int contarActivosPorEncargado(int idEncargado, int idExcluido) throws PersistenciaException;
}