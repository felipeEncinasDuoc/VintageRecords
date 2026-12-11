package org.example.vintagerecords.repository;

import org.example.vintagerecords.dao.MediaDao;
import org.example.vintagerecords.dao.MetodosDao;
import org.example.vintagerecords.dao.PersistenciaException;
import org.example.vintagerecords.model.Encargado;
import org.example.vintagerecords.model.Estado;
import org.example.vintagerecords.model.Media;
import org.example.vintagerecords.model.ValidacionException;

import java.util.List;

public class MediaRepository {


    private static MediaRepository instance;
    private final MetodosDao dao;

    private MediaRepository() {
        this.dao = new MediaDao();
    }



    public static MediaRepository getInstance() {
        if (instance == null) {
            instance = new MediaRepository();
        }
        return instance;
    }

    public List<Media> obtenerTodos() throws PersistenciaException {
        return dao.listarTodos();
    }

    public void guardar(Media media) throws PersistenciaException, ValidacionException {
        validarCargaEncargado(media);
        if (media.getId() == 0) {
            dao.insertar(media);
        } else {
            dao.actualizar(media);
        }
    }

    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
    }

    // Regla R2: un encargado tiene como máximo 4 ítems sin vender. Los vendidos no cuentan.
    private void validarCargaEncargado(Media media) throws PersistenciaException, ValidacionException {
        Encargado encargado = media.getEncargado();
        if (encargado == null) {
            throw new ValidacionException("Debe seleccionar un encargado de restauración");
        }
        if (media.getEstado().equals(Estado.VENDIDO.toString())) {
            return;
        }
        int activos = dao.contarActivosPorEncargado(encargado.getIdEncargado(), media.getId());
        if (activos >= Encargado.MAX_ITEMS_ACTIVOS) {
            throw new ValidacionException(encargado.getNombreCompleto() + " ya tiene " + activos
                    + " ítems sin vender a su cargo (máximo " + Encargado.MAX_ITEMS_ACTIVOS + ")");
        }
    }
}