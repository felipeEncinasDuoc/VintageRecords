package org.example.vintagerecords.dao;

import org.example.vintagerecords.model.Media;

import java.util.List;

public class MediaRepository {

    private final MetodosDao dao;

    public MediaRepository(MetodosDao dao) {
        this.dao = dao;
    }

    public List<Media> obtenerTodos() throws PersistenciaException {
        return dao.listarTodos();
    }

    public void guardar(Media media) throws PersistenciaException {
        if (media.getId() == 0) {
            dao.insertar(media);
        } else {
            dao.actualizar(media);
        }
    }

    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
    }
}