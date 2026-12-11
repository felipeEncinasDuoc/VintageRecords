package org.example.vintagerecords.dao;

import org.example.vintagerecords.model.Encargado;

import java.util.List;

public interface MetodosEncargadoDao {

    List<Encargado> listarEncargados() throws PersistenciaException;

    Encargado encontrarEncargado(int idEncargado) throws PersistenciaException;

    Encargado encontrarEncargadoPorNombre(String nombreCompleto) throws PersistenciaException;

    void insertar(Encargado encargado) throws PersistenciaException;
}