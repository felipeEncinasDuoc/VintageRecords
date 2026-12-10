package org.example.vintagerecords.dao;

import org.example.vintagerecords.model.Encargado;

import java.util.List;

public class EncargadoRepository {

    private final MetodosEncargadoDao dao;

    public EncargadoRepository(MetodosEncargadoDao dao) {
        this.dao = dao;
    }

    public List<Encargado> listarEncargados() throws PersistenciaException {
        return dao.listarEncargados();
    }

    public Encargado encontrarEncargado(int idEncargado) throws PersistenciaException {
        return dao.encontrarEncargado(idEncargado);
    }

    public void registrar(Encargado encargado) throws PersistenciaException {
        dao.insertar(encargado);
    }
}