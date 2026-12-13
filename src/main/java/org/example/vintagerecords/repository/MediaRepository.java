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
        if (media == null) {
            throw new ValidacionException("No hay ningún ítem para guardar");
        }
        media.validarCompleto();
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
        if (encargado.getIdEncargado() <= 0) { //validacion no aplica de momento, pero se deja por escalabilidad
            throw new ValidacionException("El encargado seleccionado no está registrado en el sistema");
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
        ObservableList<Media> listaMaestra = FXCollections.observableArrayList(dao.listarTodos());
        ObservableList<Media> listaFiltrada = FXCollections.observableArrayList();

        String textoBusqueda = (keyword != null) ? keyword.trim().toLowerCase() : "";
        boolean hayFiltroTipo = (tipoFiltro != null && !tipoFiltro.isBlank() && !tipoFiltro.equals("<Cualquiera>"));

        for (Media entry : listaMaestra) {
            //filtro por tipo
            if (hayFiltroTipo && !tipoFiltro.equalsIgnoreCase(entry.getTipo())) {
                continue;
            }

            //si no hay keyord es coincidencia
            if (textoBusqueda.isEmpty() && targetId == null) {
                listaFiltrada.add(entry);
                continue;
            }

            // coincidencia con keyword e id
            boolean coincideId = (targetId != null && targetId.intValue() == entry.getId());
            boolean coincideTexto = !textoBusqueda.isEmpty() && (
                    entry.getTitulo().toLowerCase().contains(textoBusqueda)
                            || (entry instanceof Pelicula && ((Pelicula) entry).getDirector().toLowerCase().contains(textoBusqueda))
                            || (entry instanceof Juego && ((Juego) entry).getPlataforma().toLowerCase().contains(textoBusqueda))
            );

            if (coincideId || coincideTexto) {
                listaFiltrada.add(entry);
            }
        }
        return listaFiltrada;
    }

    public int contarCargaPorEncargado(int IdEncargado, int IdExcluido) throws PersistenciaException {
        return dao.contarActivosPorEncargado(IdEncargado,IdExcluido);
    }

    public double calcularTotal(ObservableList<Media> listaMaestra,boolean incluirNoVendido){
        double total=0;
        for (Media entry:listaMaestra){
            if (incluirNoVendido){
                total+=entry.getPrecioVenta();
            }else if(entry.getEstado().equalsIgnoreCase("Vendido")){
                total+=entry.getPrecioVenta();
            }
        }
        return total;
    };


}