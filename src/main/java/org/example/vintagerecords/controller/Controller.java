package org.example.vintagerecords.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.vintagerecords.model.Media;

public class Controller {
    @FXML
    private TextField txtTitulo,txtAnno,txtPrecioCosto,txtPlataforma,txtDirector,txtDuracion;
    @FXML
    private TableView<Media> tblTablaInventario;
    @FXML
    private Button btnAgregar;
    @FXML
    private ComboBox<String> cbTipo,cbEstado;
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

}
