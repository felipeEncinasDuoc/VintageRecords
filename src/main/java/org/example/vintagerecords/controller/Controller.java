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

        } catch (PersistenciaException e) {
            mensaje(e.getMessage(),true);
        }
        cbFiltros.getItems().setAll("<Cualquiera>","Película","Juego");
        cbPlataforma.getItems().setAll(new Juego().getPlataformasDisponibles());
        clId.setCellValueFactory(new PropertyValueFactory<>("id"));
        clTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        clAnno.setCellValueFactory(new PropertyValueFactory<>("anio"));
        clPrecioCosto.setCellValueFactory(new PropertyValueFactory<>("precioCosto"));
        clTipo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTipo()));
        clPrecioVenta.setCellValueFactory(dato -> new SimpleObjectProperty<>(dato.getValue().getPrecioVenta()));
        clEstado.setCellValueFactory(dato -> new SimpleObjectProperty<>(dato.getValue().getEstado()));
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
            //convertir en mensaje lbl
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
                if(cbEstado.getValue().equalsIgnoreCase("En Restauración")
                    && !espacioDisponible("en restauración")){
                    mensaje("No se pueden pasar mas items a restauración, excede maximo de 4 pendientes",true);
                    System.out.println("No se pueden pasar mas items a restauración, excede maximo de 4 pendientes");
                    return;
                }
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
                if(cbEstado.getValue().equalsIgnoreCase("En Restauracion")
                        && !espacioDisponible("en restauración")){
                    mensaje("No se pueden pasar mas items a restauracion, excede maximo de 4 pendientes",true);
                    System.out.println("No se pueden pasar mas items a restauracion, excede maximo de 4 pendientes");
                    return;
                }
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
        } catch (ValidacionException|PersistenciaException|NumberFormatException e) {
                mensaje(e.getMessage(),true);
                System.out.println(e.getMessage());
        }
        editando=false;
        if (buscando){
            buscar(); //restaura la busqueda
        }else{
            cargarTabla();
        }
        poblarEstados();
        limpiarCampos();
        btnAgregar.setText("Agregar");

    }

    @FXML
    public void editar(){
        if (editando){
            cancelarEdicion();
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

        for (Media entry: listaMaestra){ //iteramos en listaMaestra recien refrescada para poblar listaFiltrada
            if (cbFiltros.getValue()!=null  && !cbFiltros.getValue().equals("<Cualquiera>")
                && !cbFiltros.getValue().equalsIgnoreCase(entry.getTipo())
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
        cbTipo.getSelectionModel().selectFirst();
        cargarTabla();
    }

    private void cancelarEdicion(){
        editando=false;
        btnAgregar.setText("Agregar");
        registroEnEdicion=null;
        limpiarCampos();
        poblarEstados();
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
                    ((criterio.equalsIgnoreCase("en restauración") && entry.getEstado().equalsIgnoreCase("En restauración"))
                    || (criterio.equalsIgnoreCase("películas") && entry.getTipo().equalsIgnoreCase("Película"))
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
}
