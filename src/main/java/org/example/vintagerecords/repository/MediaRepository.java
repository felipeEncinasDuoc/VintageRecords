package org.example.vintagerecords.repository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import org.example.vintagerecords.dao.MediaDao;
import org.example.vintagerecords.dao.MetodosDao;
import org.example.vintagerecords.dao.PersistenciaException;
import org.example.vintagerecords.model.*;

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

    @FXML
    public ObservableList<Media> buscar(String tipoFiltro, Integer targetId, String keyword) throws PersistenciaException {

        ObservableList <Media> listaMaestra = FXCollections.observableArrayList();
        listaMaestra.addAll(dao.listarTodos());
        ObservableList <Media> listaFiltrada = FXCollections.observableArrayList();

        if (keyword != null) {
            keyword = keyword.toLowerCase();
        }

        for (Media entry: listaMaestra){ //iteramos en listaMaestra recien refrescada para poblar listaFiltrada
            if (tipoFiltro!=null  && !tipoFiltro.equals("<Cualquiera>")
                    && !tipoFiltro.equalsIgnoreCase(entry.getTipo())
            ){//verificar si hay filtro. Si falla el filtro skip inmediato
                continue; //si falla el filtro de tipo saltamos el entry
            }
            if(keyword!=null && keyword.isBlank()){
                listaFiltrada.add(entry); //si paso filtro y no hay keyword, pasa

            }else if ((keyword!=null && !keyword.isBlank()) && //keyword existe
                    (entry.getTitulo().toLowerCase().contains(keyword) //titulo
                            || (entry instanceof Pelicula && ((Pelicula) entry).getDirector().contains(keyword)) //director
                            || (entry instanceof Juego && ((Juego) entry).getPlataforma().toLowerCase().contains(keyword)) //Plataforma
                    ))
            {
                listaFiltrada.add(entry);
            }else if(targetId!=null && targetId==entry.getId()){ //si el keyword fue aprseado a int id, se compara
                listaFiltrada.add(entry);
            }
        }
        return listaFiltrada;
    }

}