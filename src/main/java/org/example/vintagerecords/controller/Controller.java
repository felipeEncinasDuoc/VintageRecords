package org.example.vintagerecords.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.vintagerecords.dao.EncargadoDao;
import org.example.vintagerecords.dao.MediaDao;
import org.example.vintagerecords.dao.PersistenciaException;
import org.example.vintagerecords.model.*;
import org.example.vintagerecords.repository.EncargadoRepository;
import org.example.vintagerecords.repository.MediaRepository;

import java.util.HashSet;
import java.util.Set;

public class Controller {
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
        try {

            cbEncargados.setItems(FXCollections.observableArrayList(encargadoRepository.listarEncargados()));
            deshabilitarEncargados(0);

        } catch (PersistenciaException e) {
            mensaje(e.getMessage(),true);
        }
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
        boolean peliculaSeleccionada="Película".equals(cbTipo.getValue());
        boolean juegoSeleccionado="Juego".equals(cbTipo.getValue());
            cbPlataforma.setDisable(!juegoSeleccionado);
            chkMultijugador.setDisable(!juegoSeleccionado);
            txtDirector.setDisable(!peliculaSeleccionada);
            txtDuracion.setDisable(!peliculaSeleccionada);
    };

    public void agregar(){
        if (cbTipo.getValue()==null){
            mensaje("Seleccione el tipo de item",true);
            System.out.println("Seleccione el tipo de item");
            return;
        }
        try {
            Encargado encargadoDesignado=encargadoRepository.encontrarEncargadoPorNombre(cbEncargados.getValue());
            if (cbTipo.getValue().equalsIgnoreCase("Película")){
                if(!espacioDisponible("películas")){
                    mensaje("No se puede agregar mas peliculas, excede maximo de 17 items sin vender",true);
                    System.out.println("No se puede agregar mas peliculas, excede maximo de 17 items sin vender");
                    return;
                }
            //como las validaciones ocurren en setter y son accesibles al designar clase hijo,
            // se deben llamar a todos en cada if, incluyendo los atributos hereados comunes
            Pelicula nuevoIngreso=new Pelicula();
                nuevoIngreso.setTitulo(txtTitulo.getText());
                nuevoIngreso.setAnio(Integer.parseInt(txtAnno.getText()));
                nuevoIngreso.setCajaOriginal(chkEmpaque.isSelected());
                nuevoIngreso.setPrecioCosto(Integer.parseInt(txtPrecioCosto.getText()));
                nuevoIngreso.setDirector(txtDirector.getText());
                nuevoIngreso.setDuracion(Integer.parseInt(txtDuracion.getText()));
                nuevoIngreso.setEstado(Estado.fromString(cbEstado.getValue()));
                nuevoIngreso.setEncargado(encargadoDesignado);
                if (!editando){
                    mediaRepository.guardar(nuevoIngreso);
                    mensaje("Película: "+nuevoIngreso.getTitulo()+" agregada con exito.",false);
                    System.out.println("Película: "+nuevoIngreso.getTitulo()+" agregada con exito.");

                }else{

                    nuevoIngreso.setId(registroEnEdicion.getId());
                    mediaRepository.guardar(nuevoIngreso);
                    registroEnEdicion=null;
                    btnEditar.setText("Editar");
                    mensaje("Película: "+nuevoIngreso.getTitulo()+" actualizada con exito.",false);
                    System.out.println("Pelicula: "+nuevoIngreso.getTitulo()+" actualizada con exito.");

                }

        }else if(cbTipo.getValue().equalsIgnoreCase("Juego")){
                if(!espacioDisponible("juegos")){
                    mensaje("No se puede agregar mas juegos, excede maximo de 9 items sin vender",true);
                    System.out.println("No se puede agregar mas juegos, excede maximo de 9 items sin vender");
                    return;
                }
                Juego nuevoIngreso=new Juego();
                nuevoIngreso.setTitulo(txtTitulo.getText());
                nuevoIngreso.setAnio(Integer.parseInt(txtAnno.getText()));
                nuevoIngreso.setCajaOriginal(chkEmpaque.isSelected());
                nuevoIngreso.setPrecioCosto(Integer.parseInt(txtPrecioCosto.getText()));
                nuevoIngreso.setPlataforma(cbPlataforma.getValue());
                nuevoIngreso.setMultijugador(chkMultijugador.isSelected());
                nuevoIngreso.setEstado(Estado.fromString(cbEstado.getValue()));
                nuevoIngreso.setEncargado(encargadoDesignado);
                if (!editando){
                    mediaRepository.guardar(nuevoIngreso);
                    mensaje("Juego: "+nuevoIngreso.getTitulo()+" agregado con exito.",false);
                    System.out.println("Juego: "+nuevoIngreso.getTitulo()+" agregado con exito.");

                }else{
                    nuevoIngreso.setId(registroEnEdicion.getId());
                    mediaRepository.guardar(nuevoIngreso);
                    registroEnEdicion=null;
                    btnEditar.setText("Editar");
                    mensaje("Juego: "+nuevoIngreso.getTitulo()+" actualizado con exito.",false);
                    System.out.println("Juego: "+nuevoIngreso.getTitulo()+" actualizado con exito.");

                }

        }else{
            mensaje("Tipo invalido",true);
            System.out.println("Tipo invalido");
            return;
            }
        limpiarCampos();
        poblarEstados();
        btnAgregar.setText("Agregar");
        } catch (ValidacionException|PersistenciaException e) {
                mensaje(e.getMessage(),true);
                System.out.println(e.getMessage());
        }catch (NumberFormatException e){
            mensaje("Año, precio y duracion no pueden estar vacios ni contener valores no numericos",true);
        }
        editando=false;
        deshabilitarEncargados(0);
        if (buscando){
            buscar(); //restaura la busqueda
        }else{
            cargarTabla();
        }


    }

    @FXML
    public void editar(){
        if (editando){
            cancelarEdicion();
            editando=false;
            deshabilitarEncargados(0);
            return;
        }
        registroEnEdicion=tblTablaInventario.getSelectionModel().getSelectedItem();
        if (registroEnEdicion==null){
            System.out.println("Seleccione primero un item de la tabla para editarlo");
            return;
        }
        editando=true;
        btnEditar.setText("Cancelar Edicion");
        cbEstado.getItems().clear();

        btnAgregar.setText("Actualizar");

        txtTitulo.setText(registroEnEdicion.getTitulo());
        txtPrecioCosto.setText(String.valueOf(registroEnEdicion.getPrecioCosto()));
        txtAnno.setText(String.valueOf(registroEnEdicion.getAnio()));
        cbTipo.getSelectionModel().select(registroEnEdicion.getTipo());
        deshabilitarEncargados(registroEnEdicion.getId());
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
    }

    @FXML
    public void eliminar(){
        Media target=tblTablaInventario.getSelectionModel().getSelectedItem();
        try {
            mediaRepository.eliminar(target.getId());
            if (buscando){
                buscar(); //restaura la busqueda
            }else{
                cargarTabla();
            }
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());;
        }
    }

    @FXML
    public void buscar() {
        if (cbFiltros.getValue() != null && cbFiltros.getValue().equals("<Cualquiera>")
                && (txtBusqueda.getText().isBlank()) || txtBusqueda.getText()==null) {
            return;//saltamos al funcion si no hay parametro de busqueda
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
    }

    private void cancelarEdicion(){
        btnEditar.setText("Editar");
        limpiarCampos();
        poblarEstados();
        registroEnEdicion=null;
        editando=false;
        deshabilitarEncargados(0);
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

    private void deshabilitarEncargados(int idExcluido) {
        final int LIMITE_ACTIVOS = 4; // Ajusta a tu límite máximo por encargado
        Set<String> encargadosSinCupo = new HashSet<>();
        // idExcluido es 0 si no se esta editando (!editando)
        for (String nombreCompleto : cbEncargados.getItems()) {
            try {
                // buscamos el Encargado usando el String del ComboBox
                Encargado enc = encargadoRepository.encontrarEncargadoPorNombre(nombreCompleto);

                if (enc != null) {
                    // pasamos su ID  y el idExcluido
                    int carga = mediaRepository.contarCargaPorEncargado(enc.getIdEncargado(), idExcluido);

                    if (carga >= LIMITE_ACTIVOS) {
                        encargadosSinCupo.add(nombreCompleto);
                    }
                }
            } catch (PersistenciaException e) {
                mensaje(e.getMessage(), true);
                break;
            }
        }

        // aplicar el grayout en las celdas del cb
        cbEncargados.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String nombre, boolean empty) {
                super.updateItem(nombre, empty);
                if (empty || nombre == null) {
                    setText(null);
                    setDisable(false);
                    setStyle("");
                } else {
                    boolean sinCupo = encargadosSinCupo.contains(nombre);
                    if (sinCupo) {
                        setText(nombre + " (Sin cupo)");
                        setDisable(true);
                        setStyle("-fx-text-fill: #888888; -fx-opacity: 0.5; -fx-font-style: italic;");
                    } else {
                        setText(nombre);
                        setDisable(false);
                        setStyle("");
                    }
                }
            }
        });
    }


}
