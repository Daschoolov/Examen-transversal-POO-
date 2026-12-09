package cl.duoc.textilsur.controller;

import cl.duoc.textilsur.model.OrdenTextil;
import cl.duoc.textilsur.repository.TextilSurRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;


public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private Label lblMontoTotal;
    @FXML private Label lblTtotalOrdenes;
    @FXML private TableView<OrdenTextil> tblOrdenes;
    @FXML private TableColumn<OrdenTextil, String> colCodigo;
    @FXML private TableColumn<OrdenTextil, String> colTipo;
    @FXML private TableColumn<OrdenTextil, String> colCliente;
    @FXML private TableColumn<OrdenTextil, String> colEstado;
    @FXML private TableColumn<OrdenTextil, Double> colValor;

    private final TextilSurRepository textilSurRepository = new TextilSurRepository();
    private ObservableList<OrdenTextil> listaObservable;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("Estado"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("referenciaCliente"));


        colTipo.setCellValueFactory(cellData -> {
            String tipo = cellData.getValue() instanceof cl.duoc.textilsur.model.OrdenTextil ? "Bordado" : "Estampado";
            return new javafx.beans.property.SimpleStringProperty(tipo);
        });

        colValor.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().calcularValor()).asObject());

        cargarDatos();

        txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> filtrar(newValue));
    }

    private void cargarDatos() {
        listaObservable = FXCollections.observableArrayList(textilSurRepository.obtenerTodosOrdenTextils());
        tblOrdenes.setItems(listaObservable);
        actualizarTotales();
    }

    private void actualizarTotales() {
        int cantidad = listaObservable.size();
        double suma = listaObservable.stream().mapToDouble(OrdenTextil::calcularValor).sum();

        lblTtotalOrdenes.setText("Total Solicitudes: "+ cantidad);
        lblMontoTotal.setText("Monto total: $"+ suma);

    }

    private void filtrar(String texto) {
        if (texto == null || texto.isEmpty()) {
            tblOrdenes.setItems(listaObservable);
        } else {
            ObservableList<OrdenTextil> filtrados = FXCollections.observableArrayList();
            for (OrdenTextil o : listaObservable) {
                if (o.getCodigo().toLowerCase().contains(texto.toLowerCase()) ||
                o.getReferenciaCliente().toLowerCase().contains(texto.toLowerCase())) {
                    filtrados.add(o);
                }
            }
            tblOrdenes.setItems(filtrados);
        }
    }


    @FXML
    private void handleRegistrar() {
        System.out.println("Abrir ventana de registro...");
    }

    @FXML
    private void handleEditar() {
        OrdenTextil seleccion = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            mostrarAlerta("Debe seleccionar una orden para editar");
            return;
        }
        System.out.println("Editar: "+ seleccion.getCodigo());
    }

    @FXML
    private void handleEliminar() {
        OrdenTextil seleccion = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            mostrarAlerta("Debe seleccionar una orden para eliminar");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText("Eliminar Orden");
        alerta.setContentText("¿Está seguro de eliminar la orden "+ seleccion.getCodigo() + "?");

        if (alerta.showAndWait().get() == ButtonType.OK) {
            textilSurRepository.eliminarOrden(seleccion.getCodigo());
            cargarDatos();
        }
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

}
