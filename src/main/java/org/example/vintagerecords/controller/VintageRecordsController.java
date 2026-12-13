package org.example.vintagerecords.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.vintagerecords.dao.MediaDao;
import org.example.vintagerecords.dao.PersistenciaException;
import org.example.vintagerecords.model.*;
import org.example.vintagerecords.repository.EncargadoRepository;
import org.example.vintagerecords.repository.MediaRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VintageRecordsController {
    @FXML
    private TextField txtTitulo,txtAnno,txtPrecioCosto,txtDirector,txtDuracion;
    @FXML
    private TableView<Media> tblTablaInventario;
    @FXML
    private Button btnAgregar;
    @FXML
    private ComboBox<String> cbTipo;
    @FXML
    private ComboBox<String> cbEstado;
    @FXML
    private ComboBox<String> cbPlataforma;
    @FXML
    private TableColumn<Media,String> clEncargado;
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
    @FXML
    private Label lblMensaje;
    @FXML
    private Button btnEditar;
    @FXML
    private ComboBox<String> cbEncargados;

    boolean editando=false;
    boolean buscando=false;
    Media registroEnEdicion;
    ObservableList<Media> listaFiltrada=FXCollections.observableArrayList();
    ObservableList<Media> listaMaestra=FXCollections.observableArrayList();


    private final MediaRepository mediaRepository = MediaRepository.getInstance();
    private final EncargadoRepository encargadoRepository = EncargadoRepository.getInstance();
    MediaDao dao= new MediaDao();

    @FXML public void initialize(){
        cbTipo.getItems().addAll("Película","Juego");
        poblarEncargados(null);
        cbFiltros.getItems().setAll("<Cualquiera>","Película","Juego");
        cbFiltros.getSelectionModel().select("<Cualquiera>");
        cbPlataforma.getItems().setAll(new Juego().getPlataformasDisponibles());
        clId.setCellValueFactory(new PropertyValueFactory<>("id"));
        clTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        clAnno.setCellValueFactory(new PropertyValueFactory<>("anio"));
        clPrecioCosto.setCellValueFactory(new PropertyValueFactory<>("precioCosto"));
        clTipo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTipo()));
        clPrecioVenta.setCellValueFactory(dato -> new SimpleObjectProperty<>(dato.getValue().getPrecioVenta()));
        clEstado.setCellValueFactory(dato -> new SimpleObjectProperty<>(dato.getValue().getEstado()));
        clEncargado.setCellValueFactory(dato -> new SimpleObjectProperty<>(dato.getValue().getNombreEncargado()));
        cargarTabla();
        aplicarEstilos();
        poblarEstados();
        limpiarCampos();
        bloquearCampos();

    }

    @FXML
    public void aplicarEstilos(){
        clEstado.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean vacio) {
                super.updateItem(estado, vacio);

                if (vacio || estado == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(estado);

                    switch (estado) {
                        case "Encargado":
                            setStyle("-fx-text-fill: #2980b9; -fx-font-weight: bold;");
                            break;
                        case "Recibido":
                            setStyle("-fx-text-fill: #8e44ad; -fx-font-weight: bold;");
                            break;
                        case "En restauración":
                            setStyle("-fx-text-fill: #d35400; -fx-font-weight: bold;");
                            break;
                        case "En venta":
                            setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                            break;
                        case "Vendido":
                            setStyle("-fx-text-fill: #7f8c8d;");
                            break;
                        default:
                            setStyle("");
                            break;
                    }
                }
            }
        });
    }


    @FXML
    public void poblarEstados(){

        cbEstado.getItems().setAll("Encargado","Recibido","En restauración","En venta","Vendido");
        if (!editando){
            cbEstado.getSelectionModel().selectFirst();
            cbEstado.setDisable(true);
        }

    }

    @FXML
    public void cambiarTipo() {
        bloquearCampos();
    }

    public void limpiarCampos(){
        txtDuracion.clear();
        txtDirector.clear();
        cbPlataforma.getSelectionModel().select("Otro");
        txtAnno.clear();
        txtPrecioCosto.clear();
        txtTitulo.clear();
        chkMultijugador.setSelected(false);
        chkEmpaque.setSelected(false);
        cbTipo.getSelectionModel().selectFirst();
        cbEstado.getSelectionModel().selectFirst();
        cbEncargados.getSelectionModel().selectFirst();
    }

    @FXML
    public void cargarTabla(){
        listaMaestra.clear();
        listaFiltrada.clear();
        try{
            listaMaestra.setAll(mediaRepository.obtenerTodos());
            tblTablaInventario.getItems().setAll(listaMaestra);

        } catch (PersistenciaException e) {
            mensaje(e.getMessage(),true);
        }
        calcularTotal();
        tblTablaInventario.sort();
    }

    @FXML
    public void calcularTotal(){
        lblGananciaProyectada.setText(String.valueOf(mediaRepository.calcularTotal(listaMaestra,true)));
        lblGanancia.setText(String.valueOf(mediaRepository.calcularTotal(listaMaestra,false)));
    };

    @FXML
    public void bloquearCampos(){
        boolean peliculaSeleccionada="Película".equals(cbTipo.getValue());
        boolean juegoSeleccionado="Juego".equals(cbTipo.getValue());
            cbPlataforma.setDisable(!juegoSeleccionado);
            chkMultijugador.setDisable(!juegoSeleccionado);
            txtDirector.setDisable(!peliculaSeleccionada);
            txtDuracion.setDisable(!peliculaSeleccionada);
    };

    public void agregar() {
        String tipoSeleccionado = cbTipo.getValue();
        if (tipoSeleccionado == null) {
            mensaje("Seleccione el tipo de item", true);
            System.out.println("Seleccione el tipo de item");
            return;
        }

        try {
            Media nuevoIngreso;
            String etiquetaTipo;

            if (tipoSeleccionado.equalsIgnoreCase("Película")) {
                if (!editando && !espacioDisponible("películas")) {
                    mensaje("No se puede agregar mas peliculas, excede maximo de 17 items sin vender", true);
                    System.out.println("No se puede agregar mas peliculas, excede maximo de 17 items sin vender");
                    return;
                }
                Pelicula pelicula = new Pelicula();
                pelicula.setDirector(txtDirector.getText());
                pelicula.setDuracion(Integer.parseInt(txtDuracion.getText()));

                nuevoIngreso = pelicula;
                etiquetaTipo = "Película";

            } else if (tipoSeleccionado.equalsIgnoreCase("Juego")) {
                if (!editando && !espacioDisponible("juegos")) {
                    mensaje("No se puede agregar mas juegos, excede maximo de 9 items sin vender", true);
                    System.out.println("No se puede agregar mas juegos, excede maximo de 9 items sin vender");
                    return;
                }
                Juego juego = new Juego();
                juego.setPlataforma(cbPlataforma.getValue());
                juego.setMultijugador(chkMultijugador.isSelected());

                nuevoIngreso = juego;
                etiquetaTipo = "Juego";

            } else {
                mensaje("Tipo invalido", true);
                System.out.println("Tipo invalido");
                return;
            }

            nuevoIngreso.setTitulo(txtTitulo.getText());
            nuevoIngreso.setAnio(Integer.parseInt(txtAnno.getText()));
            nuevoIngreso.setCajaOriginal(chkEmpaque.isSelected());
            nuevoIngreso.setPrecioCosto(Integer.parseInt(txtPrecioCosto.getText()));
            nuevoIngreso.setEstado(Estado.fromString(cbEstado.getValue()));
            nuevoIngreso.setEncargado(encargadoRepository.encontrarEncargadoPorNombre(cbEncargados.getValue()));

            if (editando) {
                nuevoIngreso.setId(registroEnEdicion.getId());
                mediaRepository.guardar(nuevoIngreso);
                registroEnEdicion = null;
                btnEditar.setText("Editar");
                mensaje(etiquetaTipo + ": " + nuevoIngreso.getTitulo() + " actualizado con exito.", false);
                System.out.println(etiquetaTipo + ": " + nuevoIngreso.getTitulo() + " actualizado con exito.");
            } else {
                mediaRepository.guardar(nuevoIngreso);
                mensaje(etiquetaTipo + ": " + nuevoIngreso.getTitulo() + " agregado con exito.", false);
                System.out.println(etiquetaTipo + ": " + nuevoIngreso.getTitulo() + " agregado con exito.");
            }

            limpiarCampos();
            poblarEstados();
            btnAgregar.setText("Agregar");
            editando = false;

            poblarEncargados(null);

            if (buscando) {
                buscar();
            } else {
                cargarTabla();
            }
        } catch (ValidacionException | PersistenciaException e) {
            mensaje(e.getMessage(), true);
            System.out.println(e.getMessage());
        } catch (NumberFormatException e) {
            mensaje("Año, precio y duracion no pueden estar vacios ni contener valores no numericos", true);
        }
        tblTablaInventario.sort();
    }



    @FXML
    public void editar(){
        if (editando){
            cancelarEdicion();
            editando=false;
            return;
        }
        registroEnEdicion=tblTablaInventario.getSelectionModel().getSelectedItem();
        if (registroEnEdicion==null){
            mensaje("Seleccione primero un item de la tabla para editarlo",true);
            System.out.println("Seleccione primero un item de la tabla para editarlo");
            return;
        }
        editando=true;
        mensaje("Editando "+registroEnEdicion.getTitulo(),false);
        btnEditar.setText("Cancelar Edicion");
        cbEstado.getItems().clear();

        btnAgregar.setText("Actualizar");

        txtTitulo.setText(registroEnEdicion.getTitulo());
        txtPrecioCosto.setText(String.valueOf(registroEnEdicion.getPrecioCosto()));
        txtAnno.setText(String.valueOf(registroEnEdicion.getAnio()));
        cbTipo.getSelectionModel().select(registroEnEdicion.getTipo());

        poblarEncargados(registroEnEdicion);
        cbEncargados.getSelectionModel().select(registroEnEdicion.getNombreEncargado());
        if (registroEnEdicion instanceof Pelicula){
            txtDirector.setText(((Pelicula) registroEnEdicion).getDirector());
            txtDuracion.setText(String.valueOf(((Pelicula) registroEnEdicion).getDuracion()));
        }else if(registroEnEdicion instanceof Juego){
            cbPlataforma.getSelectionModel().select(((Juego) registroEnEdicion).getPlataforma());
            chkMultijugador.setSelected(((Juego) registroEnEdicion).isMultijugador());
        }
        bloquearCampos();
        if (registroEnEdicion.getEstado().equalsIgnoreCase("Encargado")){
            poblarEstados();
        }
        else if(registroEnEdicion.getEstado().equalsIgnoreCase("Recibido")){
            cbEstado.getItems().setAll("Recibido","En restauración","En venta","Vendido");
        }else if (registroEnEdicion.getEstado().equalsIgnoreCase("En restauración")){
            cbEstado.getItems().setAll("En restauración","En venta","Vendido");
        }else if(registroEnEdicion.getEstado().equalsIgnoreCase("En venta")){
            cbEstado.getItems().setAll("En venta","Vendido");
        } else if(registroEnEdicion.getEstado().equalsIgnoreCase("Vendido")){
            cbEstado.getItems().setAll("Vendido");
        }
        cbEstado.getSelectionModel().selectFirst();
        cbEstado.setDisable(false);
    }

    @FXML
    public void eliminar(){

        Media target=tblTablaInventario.getSelectionModel().getSelectedItem();
        if (target==null){
            mensaje("Seleccione primero un item de la tabla para eliminarlo.", true);
            return;
        }
        try {
            mediaRepository.eliminar(target.getId());
            mensaje(target.getTitulo()+" eliminado con exito.", false);

            if (buscando){
                buscar(); //restaura la busqueda
            }else{
                cargarTabla();
            }
        } catch (PersistenciaException e) {
            mensaje(e.getMessage(), true);
        }
        tblTablaInventario.sort();
        if (editando){
            poblarEncargados(registroEnEdicion);
        }else{
            poblarEncargados(null);
        }
    }

    @FXML
    public void buscar() {
        if ((cbFiltros.getValue() == null || cbFiltros.getValue().equals("<Cualquiera>"))
                && (txtBusqueda.getText() == null || txtBusqueda.getText().isBlank())) {
            buscando = false;
            cargarTabla();
            calcularTotal();
            return; // restauramos la tabla completa y salimos
        }
        buscando=true;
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
        try {
            listaFiltrada.setAll(mediaRepository.buscar(cbFiltros.getValue(),targetId,keyword));
        } catch (PersistenciaException e) {
            mensaje(e.getMessage(),true);
        }
        tblTablaInventario.getItems().setAll(listaFiltrada);
        tblTablaInventario.sort();
        calcularTotal();
    }

    @FXML
    private void limpiarFiltros(){
        buscando=false;
        listaFiltrada.clear();
        txtBusqueda.clear();
        cbFiltros.getSelectionModel().selectFirst();
        cbFiltros.getSelectionModel().selectFirst();
        cargarTabla();
        tblTablaInventario.sort();
    }

    private void cancelarEdicion(){
        btnEditar.setText("Editar");
        btnAgregar.setText("Agregar");
        limpiarCampos();
        editando=false;
        poblarEstados();
        registroEnEdicion=null;
        poblarEncargados(null);
    }

    @FXML
    public void mensaje(String texto,boolean error){
        lblMensaje.setText(texto);
        if (error) {
            lblMensaje.setStyle("-fx-text-fill: firebrick; -fx-font-weight: bold;");
        } else {
            lblMensaje.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        }
    }

    public boolean espacioDisponible(String criterio){
        int contador=0;
        int limiteItems=0;
            for (Media entry:listaMaestra){
                if ( //revisa si forma parte del criterio y luego si no esta vendido
                    ((criterio.equalsIgnoreCase("películas") && entry.getTipo().equalsIgnoreCase("Película"))
                    || (criterio.equalsIgnoreCase("juegos") && entry.getTipo().equalsIgnoreCase("Juego")))
                    && !entry.getEstado().equalsIgnoreCase("Vendido")
                ){
                    contador+=1;
                }
            }
        if (criterio.equalsIgnoreCase("en restauración")){
            limiteItems=4;
        }else if (criterio.equalsIgnoreCase("películas")){
            limiteItems=17;
        }else if(criterio.equalsIgnoreCase("juegos")){
            limiteItems=9;
        }
        if (contador>=limiteItems){
            return false;
        }else{
            return true;
        }
    }


    public void poblarEncargados(Media mediaEnEdicion) {
        try {
            List<String> listaEncargados = encargadoRepository.listarEncargados();
            List<String> encargadosLlenos = new ArrayList<>();
            int idMediaEnEdicion = (mediaEnEdicion != null) ? mediaEnEdicion.getId() : 0;

            for (String nombre : listaEncargados) {
                Encargado enc = encargadoRepository.encontrarEncargadoPorNombre(nombre);
                if (enc != null && mediaRepository.contarCargaPorEncargado(enc.getIdEncargado(), idMediaEnEdicion) >= 4) {
                    encargadosLlenos.add(nombre);
                }
            }

            cbEncargados.setItems(FXCollections.observableArrayList(listaEncargados));

            cbEncargados.setCellFactory(lv -> new ListCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setDisable(false);
                        setStyle("");
                    } else {
                        boolean lleno = encargadosLlenos.contains(item);
                        setText(lleno ? item + " (Carga máxima)" : item);
                        setDisable(lleno);
                        setStyle(lleno ? "-fx-text-fill: gray; -fx-opacity: 0.6;" : "");
                    }
                }
            });
            //setea el combobox en el encargado actual si esta editando, o en el primero disponible si no
            if (mediaEnEdicion != null && mediaEnEdicion.getEncargado() != null) {
                cbEncargados.setValue(mediaEnEdicion.getEncargado().getNombreCompleto());
            } else {
                String primerDisponible = listaEncargados.stream()
                        .filter(nombre -> !encargadosLlenos.contains(nombre))
                        .findFirst()
                        .orElse(null);
                cbEncargados.setValue(primerDisponible);
            }
        } catch (PersistenciaException e) {
            mensaje(e.getMessage(), true);
        }
    }




}
