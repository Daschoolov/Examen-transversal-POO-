package cl.duoc.textilsur.controller;

import cl.duoc.textilsur.model.Cliente;
import cl.duoc.textilsur.model.OrdenTextil;
import cl.duoc.textilsur.model.OrdenTextilBordado;
import cl.duoc.textilsur.model.OrdenTextilEstampado;
import cl.duoc.textilsur.repository.TextilSurRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Locale;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtPuntadas;

    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtCliente;
    @FXML private ComboBox<String> cmbHilo;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private ComboBox<String> cmbAcabado;

    @FXML private VBox boxBordado;
    @FXML private VBox boxEstampado;

    @FXML private Label lblMontoTotal;
    @FXML private Label lblTotalOrdenes;
    @FXML private Label lblEstado;

    @FXML private TableView<OrdenTextil> tblOrdenes;
    @FXML private TableColumn<OrdenTextil, String> colCodigo;
    @FXML private TableColumn<OrdenTextil, String> colTipo;
    @FXML private TableColumn<OrdenTextil, String> colCliente;
    @FXML private TableColumn<OrdenTextil, String> colEstado;
    @FXML private TableColumn<OrdenTextil, Double> colValor;

    private final TextilSurRepository textilSurRepository = new TextilSurRepository();
    private ObservableList<OrdenTextil> listaObservable = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabla();

        cmbTipo.valueProperty().addListener((observable, anterior, nuevo) -> actualizarCamposTipo());
        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> filtrar(nuevo));

        try {
            cargarDatos();
            mostrarEstado("Conectado. Seleccione una orden para editarla.");
        } catch (RuntimeException ex) {
            mostrarError("No fue posible cargar la información desde MySQL. " + ex.getMessage());
        }
    }

    private void configurarCombos() {
        cmbTipo.setItems(FXCollections.observableArrayList("Bordado", "Estampado"));
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbHilo.setItems(FXCollections.observableArrayList("Normal", "Especial"));
        cmbTamano.setItems(FXCollections.observableArrayList("Pequeño", "Grande"));
        cmbAcabado.setItems(FXCollections.observableArrayList("Mate", "Brillante"));

        cmbTipo.getSelectionModel().select("Bordado");
        cmbEstado.getSelectionModel().select("Pendiente");
        cmbHilo.getSelectionModel().select("Normal");
        cmbTamano.getSelectionModel().select("Pequeño");
        cmbAcabado.getSelectionModel().select("Mate");

        actualizarCamposTipo();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(fila ->
                new SimpleStringProperty(fila.getValue().getCodigo()));

        colTipo.setCellValueFactory(fila -> {
            String tipo = fila.getValue() instanceof OrdenTextilBordado
                    ? "Bordado" : "Estampado";
            return new SimpleStringProperty(tipo);
        });

        colCliente.setCellValueFactory(fila ->
                new SimpleStringProperty(fila.getValue().getReferenciaCliente()));

        colEstado.setCellValueFactory(fila ->
                new SimpleStringProperty(fila.getValue().getEstado()));

        colValor.setCellValueFactory(fila ->
                new SimpleDoubleProperty(fila.getValue().calcularValor()).asObject());

        tblOrdenes.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, seleccion) -> {
                    if (seleccion != null) {
                        mostrarEnFormulario(seleccion);
                    }
                });
    }

    private void cargarDatos() {
        listaObservable = FXCollections.observableArrayList(
                textilSurRepository.obtenerTodosOrdenTextils()
        );
        tblOrdenes.getSelectionModel().clearSelection();
        filtrar(txtBuscar.getText());
        actualizarTotales();
    }

    private void actualizarTotales() {
        int cantidad = listaObservable.size();
        double suma = listaObservable.stream()
                .mapToDouble(OrdenTextil::calcularValor)
                .sum();

        lblTotalOrdenes.setText("Total de órdenes: " + cantidad);
        lblMontoTotal.setText("Monto total: $" + String.format(Locale.forLanguageTag("es-CL"), "%,.0f", suma));
    }

    private void filtrar(String texto) {
        if (listaObservable == null) {
            return;
        }

        String criterio = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        if (criterio.isEmpty()) {
            tblOrdenes.setItems(listaObservable);
            return;
        }

        ObservableList<OrdenTextil> filtrados = FXCollections.observableArrayList();
        for (OrdenTextil orden : listaObservable) {
            boolean coincide = orden.getCodigo().toLowerCase(Locale.ROOT).contains(criterio)
                    || orden.getReferenciaCliente().toLowerCase(Locale.ROOT).contains(criterio)
                    || orden.getDescripcion().toLowerCase(Locale.ROOT).contains(criterio);

            if (coincide) {
                filtrados.add(orden);
            }
        }
        tblOrdenes.setItems(filtrados);
    }

    private void actualizarCamposTipo() {
        boolean esBordado = "Bordado".equals(cmbTipo.getValue());
        boxBordado.setVisible(esBordado);
        boxBordado.setManaged(esBordado);
        boxEstampado.setVisible(!esBordado);
        boxEstampado.setManaged(!esBordado);
    }

    private OrdenTextil leerFormulario(String codigo) {
        String descripcion = txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            throw new IllegalArgumentException("Ingrese la descripción de la orden.");
        }

        int cantidad = convertirEntero(txtCantidad.getText(), "La cantidad de prendas");
        String estado = cmbEstado.getValue();
        String cliente = txtCliente.getText() == null ? "" : txtCliente.getText().trim();
        String tipo = cmbTipo.getValue();

        if (estado == null) {
            throw new IllegalArgumentException("Seleccione el estado de la orden.");
        }
        if (cliente.isBlank()) {
            throw new IllegalArgumentException("Ingrese el código del cliente (por ejemplo, ENT-0001).");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de trabajo.");
        }

        if (textilSurRepository.obtenerClientes(cliente) == null) {
            // 1. Pedir Nombre
            TextInputDialog dialogNombre = new TextInputDialog();
            dialogNombre.setTitle("Registrar Nuevo Cliente");
            dialogNombre.setHeaderText("El cliente " + cliente + " no existe en la base de datos.");
            dialogNombre.setContentText("Por favor, ingrese el nombre del cliente:");
            String nombre = dialogNombre.showAndWait().orElse("").trim();

            if (nombre.isEmpty()) {
                throw new IllegalArgumentException("Registro cancelado. Debe ingresar un nombre para el nuevo cliente.");
            }

            TextInputDialog dialogCorreo = new TextInputDialog();
            dialogCorreo.setTitle("Registrar Nuevo Cliente");
            dialogCorreo.setHeaderText("Ingrese el correo electrónico para " + nombre + ":");
            dialogCorreo.setContentText("Correo:");
            String correo = dialogCorreo.showAndWait().orElse("").trim();

            if (correo.isEmpty()) {
                throw new IllegalArgumentException("Registro cancelado. Debe ingresar un correo para el nuevo cliente.");
            }

            try {
                Cliente nuevoCliente = new Cliente(cliente, nombre, correo);
                textilSurRepository.registrarCliente(nuevoCliente);
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Error al registrar cliente: " + ex.getMessage());
            }
        }
        // =====================================================================

        if ("Bordado".equals(tipo)) {
            int puntadas = convertirEntero(txtPuntadas.getText(), "Las puntadas");
            if (cmbHilo.getValue() == null) {
                throw new IllegalArgumentException("Seleccione el tipo de hilo.");
            }

            return new OrdenTextilBordado(
                    codigo,
                    descripcion,
                    cantidad,
                    estado,
                    cliente,
                    puntadas,
                    cmbHilo.getValue()
            );
        }

        if (cmbTamano.getValue() == null || cmbAcabado.getValue() == null) {
            throw new IllegalArgumentException("Seleccione el tamaño y el acabado del estampado.");
        }

        return new OrdenTextilEstampado(
                codigo,
                descripcion,
                cantidad,
                estado,
                cliente,
                cmbTamano.getValue(),
                cmbAcabado.getValue()
        );
    }

    private int convertirEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(campo + " debe ser un número entero.");
        }
    }

    private void mostrarEnFormulario(OrdenTextil orden) {
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setEditable(false);
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidadPrendas()));
        txtCliente.setText(orden.getReferenciaCliente());
        cmbEstado.setValue(orden.getEstado());

        if (orden instanceof OrdenTextilBordado bordado) {
            cmbTipo.setValue("Bordado");
            txtPuntadas.setText(String.valueOf(bordado.getPuntadas()));
            cmbHilo.setValue(bordado.getHilo());
        } else if (orden instanceof OrdenTextilEstampado estampado) {
            cmbTipo.setValue("Estampado");
            cmbTamano.setValue(estampado.getTamano());
            cmbAcabado.setValue(estampado.getAcabado());
        }

        // El tipo no se cambia en una edición porque cada subtipo tiene su propia tabla de detalle.
        cmbTipo.setDisable(true);
        mostrarEstado("Editando la orden " + orden.getCodigo());
    }

    @FXML
    private void handleRegistrar() {
        try {
            String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
            OrdenTextil nuevaOrden = leerFormulario(codigo);

            textilSurRepository.registrarOrdenTextil(nuevaOrden);
            cargarDatos();
            actualizarTotales();
            limpiarFormulario();
            mostrarEstado("Orden " + codigo + " registrada correctamente.");
        } catch (RuntimeException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void handleEditar() {
        OrdenTextil seleccion = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            mostrarAdvertencia("Seleccione una orden de la tabla antes de editarla.");
            return;
        }

        try {
            OrdenTextil ordenActualizada = leerFormulario(seleccion.getCodigo());
            // Se asigna explícitamente el estado elegido en el formulario antes de persistirlo.
            ordenActualizada.setEstado(cmbEstado.getValue());
            textilSurRepository.actualizarOrden(ordenActualizada);
            String codigo = seleccion.getCodigo();
            cargarDatos();
            actualizarTotales();
            limpiarFormulario();
            mostrarEstado("Orden " + codigo + " actualizada correctamente.");
        } catch (RuntimeException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void handleEliminar() {
        OrdenTextil seleccion = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            mostrarAdvertencia("Seleccione una orden de la tabla antes de eliminarla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar orden " + seleccion.getCodigo());
        confirmacion.setContentText("¿Está seguro de que desea eliminar esta orden?");

        ButtonType respuesta = confirmacion.showAndWait().orElse(ButtonType.CANCEL);
        if (respuesta.equals(ButtonType.OK)) {
            try {
                String codigo = seleccion.getCodigo();
                textilSurRepository.eliminarOrden(codigo);
                cargarDatos();
                actualizarTotales();
                limpiarFormulario();
                mostrarEstado("Orden " + codigo + " eliminada correctamente.");
            } catch (RuntimeException ex) {
                mostrarError(ex.getMessage());
            }
        }
    }

    @FXML
    private void handleLimpiar() {
        limpiarFormulario();
    }

    private void limpiarFormulario() {
        tblOrdenes.getSelectionModel().clearSelection();

        txtCodigo.clear();
        txtCodigo.setEditable(true);
        txtDescripcion.clear();
        txtCantidad.clear();
        txtPuntadas.clear();

        cmbTipo.setDisable(false);
        cmbTipo.setValue("Bordado");
        cmbEstado.setValue("Pendiente");
        cmbHilo.setValue("Normal");
        cmbTamano.setValue("Pequeño");
        cmbAcabado.setValue("Mate");
        txtCliente.clear();

        actualizarCamposTipo();
    }

    @FXML
    private void handleRecargar() {
        try {
            cargarDatos();
            mostrarEstado("Datos recargados.");
        } catch (RuntimeException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void mostrarEstado(String mensaje) {
        lblEstado.setText(mensaje);
    }

    private void mostrarAdvertencia(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Atención");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
        mostrarEstado(mensaje);
    }

    private void mostrarError(String mensaje) {
        String detalle = (mensaje == null || mensaje.isBlank())
                ? "Ocurrió un error inesperado."
                : mensaje;

        lblEstado.setText("Error: " + detalle);
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText("No se pudo completar la operación");
        alerta.setContentText(detalle);
        alerta.showAndWait();
    }
}
