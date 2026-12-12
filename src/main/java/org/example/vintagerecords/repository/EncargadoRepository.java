package org.example.vintagerecords.repository;

import org.example.vintagerecords.dao.EncargadoDao;
import org.example.vintagerecords.dao.MetodosEncargadoDao;
import org.example.vintagerecords.dao.PersistenciaException;
import org.example.vintagerecords.model.Encargado;
import org.example.vintagerecords.model.ValidacionException;

import java.util.List;

public class EncargadoRepository {

    private static EncargadoRepository instance;

    private final MetodosEncargadoDao dao;

    private EncargadoRepository() {
        this.dao = new EncargadoDao();
    }

    public static EncargadoRepository getInstance() {
        if (instance == null) {
            instance = new EncargadoRepository();
        }
        return instance;
    }


    public List<String> listarEncargados() throws PersistenciaException {
        return dao.listarEncargados().stream()
                .map(Encargado::getNombreCompleto) // O Encargado::getNombre si solo quieres el primer nombre
                .toList();
    }

    public Encargado encontrarEncargado(int idEncargado) throws PersistenciaException {
        return dao.encontrarEncargado(idEncargado);
    }

    // Recibe el nombre elegido en el ComboBox y devuelve el Encargado completo
    public Encargado encontrarEncargadoPorNombre(String nombreCompleto) throws PersistenciaException {
        return dao.encontrarEncargadoPorNombre(nombreCompleto);
    }

    public void registrar(Encargado encargado) throws PersistenciaException, ValidacionException {
        if (encargado == null) {
            throw new ValidacionException("No hay ningún encargado para registrar");
        }
        encargado.validarCompleto();
        dao.insertar(encargado);
    }
}