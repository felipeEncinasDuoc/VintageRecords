package org.example.vintagerecords.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.vintagerecords.dao.MediaDao;
import org.example.vintagerecords.dao.PersistenciaException;
import org.example.vintagerecords.model.Juego;
import org.example.vintagerecords.model.Media;
import org.example.vintagerecords.model.Pelicula;

import java.sql.SQLException;

public class Controller {
    @FXML
    private TextField txtTitulo,txtAnno,txtPrecioCosto,txtPlataforma,txtDirector,txtDuracion;
    @FXML
    private TableView<Media> tblTablaInventario;
    @FXML
    private Button btnAgregar;
    @FXML
    private ComboBox<String> cbTipo;
    @FXML
    private ComboBox<String> cbEstado;
    @FXML
    private Button btnAvanzarEstado;
    @FXML
    private CheckBox chkEmpaque,chkMultijugador;
    @FXML
    private TableColumn<Media,String> clTitulo;
    @FXML
    private TableColumn<Media,String> clTipo;
    @FXML
    private TableColumn<Media,Integer> clId;
    @FXML
    private TableColumn<Media,Integer> clAnno;
    @FXML
    private TableColumn<Media,Integer> clPrecioCosto;
    @FXML
    private TableColumn<Media,Integer> clPrecioVenta;
    @FXML
    private TableColumn<Media,String> clEstado;
    @FXML
    private Label lblGanancia, lblGananciaProyectada;
    @FXML
    private ComboBox<String> cbFiltros;
    @FXML
    private TextField txtBusqueda;


    boolean editando=false;
    Media registroEnEdicion;
    ObservableList<Media> listaFiltrada=FXCollections.observableArrayList();
    ObservableList<Media> listaMaestra=FXCollections.observableArrayList();

    MediaDao dao= new MediaDao();

    @FXML public void initialize(){
        cbTipo.getItems().addAll("Pelicula","Videojuego");
        cbFiltros.getItems().setAll("<Cualquiera>","Pelicula","Videojuego");
        cbEstado.setDisable(!editando);
        poblarEstados();
        bloquearCampos();
    }

    @FXML
    public void poblarEstados(){
        if (!editando){
            cbEstado.getItems().setAll("Encargado","Recibido","En restauracion","En venta","Vendido");
        }
    }

    @FXML
    public void cambiarTipo() {
        bloquearCampos();
    }

    public void limpiarCampos(){
        txtDuracion.clear();
        txtDirector.clear();
        txtPlataforma.clear();
        txtAnno.clear();
        txtPrecioCosto.clear();
        txtTitulo.clear();
        chkMultijugador.setSelected(false);
        chkEmpaque.setSelected(false);
    }

    @FXML
    public void cargarTabla(){
        listaMaestra.clear();
        listaFiltrada.clear();
        try{
            listaMaestra.setAll(dao.listarTodos());
            tblTablaInventario.getItems().setAll(listaMaestra);
        } catch (PersistenciaException e) {
            System.out.println("Error de carga SQL");
            //convertir en mensaje lbl
        }

    }

    @FXML
    public void calcularTotal(){
        double totalProyectado=0;
        double total=0;
        for (Media entry:listaMaestra){
            totalProyectado+=entry.getPrecioVenta();
            if (entry.getEstado().equalsIgnoreCase("Vendido")){
                total+=entry.getPrecioVenta();
            }
        }
        lblGananciaProyectada.setText(String.valueOf(totalProyectado));
        lblGanancia.setText(String.valueOf(total));
    };

    @FXML
    public void bloquearCampos(){
        boolean peliculaSeleccionada="Pelicula".equals(cbTipo.getValue());
        boolean juegoSeleccionado="Videojuego".equals(cbTipo.getValue());
            txtPlataforma.setDisable(!juegoSeleccionado);
            chkMultijugador.setDisable(!juegoSeleccionado);
            txtDirector.setDisable(!peliculaSeleccionada);
            txtDuracion.setDisable(!peliculaSeleccionada);
        cbEstado.setDisable(editando);
    };

    public void agregar(){
        if(editando){
            btnAgregar.setText("Actualizar");
        }else{
            btnAgregar.setText("Agregar");
        }
        //dao.instertar();
        editando=false;
        cargarTabla();
        calcularTotal();
        poblarEstados();
        //insertar media diferida por if de tipo, usando constructor como argumento
        //incluir validaciones
        System.out.println("TEST: insertado");
        limpiarCampos();
    }

    @FXML
    public void editar(){
        Media seleccionado=tblTablaInventario.getSelectionModel().getSelectedItem();
        if (seleccionado!=null){
            editando=true;
            registroEnEdicion=seleccionado;
            cbEstado.getItems().clear();
        }


        //el siguiente snippet ajusta las opciones de estado de manera que
        //siempre sea progresiva. Quitar comentarios cuando se implemente getter
        //setear textfields a atributos
        if (registroEnEdicion.getEstado().equalsIgnoreCase("Encargado")){
            poblarEstados();
        }
        else if(registroEnEdicion.getEstado().equalsIgnoreCase("Recibido")){
            cbEstado.getItems().setAll("Recibido","En restauracion","En venta","Vendido");
        }else if (registroEnEdicion.getEstado().equalsIgnoreCase("En restauracion")){
            cbEstado.getItems().setAll("En restauracion","En venta","Vendido");
        }else if(registroEnEdicion.getEstado().equalsIgnoreCase("En venta")){
            cbEstado.getItems().setAll("En venta","Vendido");
        } else if(registroEnEdicion.getEstado().equalsIgnoreCase("Vendido")){
            cbEstado.getItems().setAll("Vendido");
        }
    }

    @FXML
    public void eliminar(){
        Media target=tblTablaInventario.getSelectionModel().getSelectedItem();
        //dao.eliminar(target.getId());
    }

    @FXML
    public void buscar() {
        if (cbFiltros.getValue() != null && cbFiltros.getValue().equals("<Cualquiera>")
                && (txtBusqueda.getText().isBlank()) || txtBusqueda.getText()==null) {
            return;//saltamos al funcion si no hay parametro de busqueda
        }
        cargarTabla();
        listaFiltrada.clear(); //refresh

        String keyword = txtBusqueda.getText(); //preparamos parametros de busqueda
        if (keyword != null) {
            keyword = keyword.toLowerCase();
        }
        Integer targetId; //integer para permitir null
        try {
            targetId = Integer.parseInt(txtBusqueda.getText().trim());
        } catch (NumberFormatException e) {
            targetId = null;
            //si lo ingresado no es numerico, se deja null
        }

        for (Media entry: listaMaestra){ //iteramos en listaMaestra recien refrescada para poblar listaFiltrada
            if (!cbFiltros.getValue().equals("<Cualquiera>")
                && !entry.getClass().getSimpleName().equals(cbFiltros.getValue())){

            }else if(keyword!=null && keyword.isBlank()){
                listaFiltrada.add(entry); //si paso filtro y no hay keyword, pasa
            }else if ((keyword!=null || !keyword.isBlank()) && //keyword existe
                    (entry.getTitulo().toLowerCase().contentEquals(keyword) //titulo
                    || (entry instanceof Pelicula && ((Pelicula) entry).getDirector().contentEquals(keyword)) //director
                    || (entry instanceof Juego && ((Juego) entry).getPlataforma().toLowerCase().contentEquals(keyword)) //Plataforma
                    ))
                {
                listaFiltrada.add(entry);
            }else if(targetId!=null && targetId==entry.getId()){//true es placeholder, comparar id cuando haya getter
                listaFiltrada.add(entry);
            }
        }
        tblTablaInventario.getItems().setAll(listaFiltrada);
        tblTablaInventario.sort();
    }

    @FXML
    private void limpiarFiltros(){
        listaFiltrada.clear();
        txtBusqueda.clear();
        cbFiltros.getSelectionModel().selectFirst();
        cargarTabla();
    }

}
