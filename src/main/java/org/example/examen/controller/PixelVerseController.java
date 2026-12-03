package org.example.examen.controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import org.example.examen.model.CartaColeccionable;
import org.example.examen.model.Clasificacion;
import org.example.examen.model.EdicionCarta;
import org.example.examen.model.EstadoProducto;
import org.example.examen.model.Plataforma;
import org.example.examen.model.Producto;
import org.example.examen.model.Proveedor;
import org.example.examen.model.RarezaCarta;
import org.example.examen.model.Videojuego;
import org.example.examen.repository.ProductoRepository;
import org.example.examen.repository.ProveedorRepository;

import java.sql.SQLException;
import java.util.Optional;

public class PixelVerseController {

    private static final int MAX_PRODUCTOS_PROVEEDOR = 5;
    private static final int MAX_VIDEOJUEGOS_ACTIVOS = 20;
    private static final int MAX_CARTAS_ACTIVAS = 50;

    @FXML
    private ComboBox<String> cbTipoProducto;

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtMarca;

    @FXML
    private TextField txtPrecioBase;

    @FXML
    private TextField txtStock;

    @FXML
    private ComboBox<EstadoProducto> cbEstado;

    @FXML
    private ComboBox<Proveedor> cbProveedor;

    @FXML
    private ComboBox<Plataforma> cbPlataforma;

    @FXML
    private ComboBox<Clasificacion> cbClasificacion;

    @FXML
    private ComboBox<RarezaCarta> cbRareza;

    @FXML
    private ComboBox<EdicionCarta> cbEdicion;

    @FXML
    private Label lblPrecioVenta;

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<Producto> tblProductos;

    @FXML
    private TableColumn<Producto, String> colCodigo;

    @FXML
    private TableColumn<Producto, String> colTipo;

    @FXML
    private TableColumn<Producto, String> colNombre;

    @FXML
    private TableColumn<Producto, String> colMarca;

    @FXML
    private TableColumn<Producto, Double> colPrecioBase;

    @FXML
    private TableColumn<Producto, Double> colPrecioVenta;

    @FXML
    private TableColumn<Producto, Integer> colStock;

    @FXML
    private TableColumn<Producto, String> colEstado;

    @FXML
    private TableColumn<Producto, String> colProveedor;

    @FXML
    private TextField txtRutProveedor;

    @FXML
    private TextField txtNombreEmpresa;

    @FXML
    private TextField txtTelefonoProveedor;

    @FXML
    private TextField txtCorreoProveedor;

    private final ProductoRepository productoRepository = new ProductoRepository();
    private final ProveedorRepository proveedorRepository = new ProveedorRepository();
    private final ObservableList<Producto> listaProductos = FXCollections.observableArrayList();
    private final ObservableList<Proveedor> listaProveedores = FXCollections.observableArrayList();

    private Producto productoEnEdicion;

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabla();
        configurarListeners();
        cargarDatos();
        actualizarCamposPorTipo();
        cbEstado.setDisable(true);
    }

    private void configurarCombos() {
        cbTipoProducto.setItems(FXCollections.observableArrayList("VIDEOJUEGO", "CARTA"));
        cbTipoProducto.setValue("VIDEOJUEGO");

        cbEstado.setItems(FXCollections.observableArrayList(EstadoProducto.values()));
        cbEstado.setValue(EstadoProducto.DISPONIBLE);

        cbPlataforma.setItems(FXCollections.observableArrayList(Plataforma.values()));
        cbClasificacion.setItems(FXCollections.observableArrayList(Clasificacion.values()));
        cbRareza.setItems(FXCollections.observableArrayList(RarezaCarta.values()));
        cbEdicion.setItems(FXCollections.observableArrayList(EdicionCarta.values()));

        cbProveedor.setItems(listaProveedores);
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue() instanceof Videojuego ? "VIDEOJUEGO" : "CARTA"
        ));
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colMarca.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMarcaOFranquicia()));
        colPrecioBase.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getPrecioBase()).asObject());
        colPrecioVenta.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().calcularPrecioVenta()).asObject());
        colStock.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getStock()).asObject());
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado().name()));
        colProveedor.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getProveedor().getNombreEmpresa()));

        tblProductos.setItems(listaProductos);
    }

    private void configurarListeners() {
        cbTipoProducto.valueProperty().addListener((obs, oldVal, newVal) -> {
            actualizarCamposPorTipo();
            actualizarVistaPrecioVenta();
        });

        txtPrecioBase.textProperty().addListener((obs, oldVal, newVal) -> actualizarVistaPrecioVenta());
        cbRareza.valueProperty().addListener((obs, oldVal, newVal) -> actualizarVistaPrecioVenta());

        tblProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, seleccionado) -> {
            if (seleccionado != null) {
                cargarProductoEnFormulario(seleccionado);
            }
        });
    }

    private void cargarDatos() {
        try {
            listaProveedores.setAll(proveedorRepository.listarTodos());
            listaProductos.setAll(productoRepository.listarTodos());
        } catch (SQLException e) {
            mostrarError("Error al cargar datos desde la base de datos: " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esVideojuego = "VIDEOJUEGO".equals(cbTipoProducto.getValue());

        cbPlataforma.setDisable(!esVideojuego);
        cbClasificacion.setDisable(!esVideojuego);
        if (!esVideojuego) {
            cbPlataforma.setValue(null);
            cbClasificacion.setValue(null);
        }

        cbRareza.setDisable(esVideojuego);
        cbEdicion.setDisable(esVideojuego);
        if (esVideojuego) {
            cbRareza.setValue(null);
            cbEdicion.setValue(null);
        }
    }

    private void actualizarVistaPrecioVenta() {
        String textoPrecio = txtPrecioBase.getText();
        if (textoPrecio == null || textoPrecio.isBlank()) {
            lblPrecioVenta.setText("$0.00");
            return;
        }

        try {
            double precioBase = Double.parseDouble(textoPrecio.trim().replace(",", "."));
            if (precioBase <= 0) {
                lblPrecioVenta.setText("$0.00");
                return;
            }

            double precioFinal;
            if ("VIDEOJUEGO".equals(cbTipoProducto.getValue())) {
                precioFinal = precioBase * 1.15;
            } else {
                RarezaCarta rareza = cbRareza.getValue();
                precioFinal = rareza != null ? precioBase * (1 + rareza.getPorcentajeExtra()) : precioBase;
            }
            lblPrecioVenta.setText(String.format("$%.2f", precioFinal));
        } catch (NumberFormatException e) {
            lblPrecioVenta.setText("$0.00");
        }
    }

    @FXML
    public void guardarProducto() {
        try {
            String tipo = cbTipoProducto.getValue();
            String codigo = txtCodigo.getText();
            String nombre = txtNombre.getText();
            String marca = txtMarca.getText();
            double precioBase = parsearPrecio(txtPrecioBase.getText());
            int stock = parsearStock(txtStock.getText());
            Proveedor proveedor = cbProveedor.getValue();

            if (proveedor == null) {
                mostrarAlerta("Debe seleccionar un proveedor.");
                return;
            }

            EstadoProducto estado = productoEnEdicion == null
                    ? EstadoProducto.DISPONIBLE
                    : (cbEstado.getValue() != null ? cbEstado.getValue() : EstadoProducto.DISPONIBLE);

            if (productoEnEdicion == null && productoRepository.existeCodigo(codigo)) {
                mostrarAlerta("Ya existe un producto registrado con ese código.");
                return;
            }

            String codigoExcluir = productoEnEdicion != null ? productoEnEdicion.getCodigo() : null;
            int productosProveedor = proveedorRepository.contarProductosAsociados(proveedor.getIdProveedor());
            if (productoEnEdicion == null || productoEnEdicion.getProveedor().getIdProveedor() != proveedor.getIdProveedor()) {
                if (productosProveedor >= MAX_PRODUCTOS_PROVEEDOR) {
                    mostrarAlerta("El proveedor ya alcanzó el límite máximo de 5 productos asociados.");
                    return;
                }
            }

            if (estado != EstadoProducto.DESCONTINUADO) {
                int activosActuales = productoRepository.contarActivosPorTipo(tipo, codigoExcluir);
                int limite = "VIDEOJUEGO".equals(tipo) ? MAX_VIDEOJUEGOS_ACTIVOS : MAX_CARTAS_ACTIVAS;
                if (activosActuales >= limite) {
                    String nombreTipo = "VIDEOJUEGO".equals(tipo) ? "videojuegos" : "cartas coleccionables";
                    mostrarAlerta("Se alcanzó la capacidad máxima de " + limite + " " + nombreTipo + " activos.");
                    return;
                }
            }

            Producto producto = construirProducto(tipo, codigo, nombre, marca, precioBase, stock, estado, proveedor);

            if (productoEnEdicion == null) {
                productoRepository.guardar(producto);
                mostrarInfo("Producto registrado correctamente.");
            } else {
                productoRepository.actualizar(producto);
                mostrarInfo("Producto actualizado correctamente.");
            }

            cargarDatos();
            limpiarFormularioProducto();
        } catch (IllegalArgumentException e) {
            mostrarAlerta(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de base de datos al guardar producto: " + e.getMessage());
        }
    }

    private Producto construirProducto(String tipo, String codigo, String nombre, String marca,
                                       double precioBase, int stock, EstadoProducto estado, Proveedor proveedor) {
        if ("VIDEOJUEGO".equals(tipo)) {
            return new Videojuego(
                    codigo,
                    nombre,
                    marca,
                    precioBase,
                    stock,
                    estado,
                    proveedor,
                    cbPlataforma.getValue(),
                    cbClasificacion.getValue()
            );
        }
        if ("CARTA".equals(tipo)) {
            return new CartaColeccionable(
                    codigo,
                    nombre,
                    marca,
                    precioBase,
                    stock,
                    estado,
                    proveedor,
                    cbRareza.getValue(),
                    cbEdicion.getValue()
            );
        }
        throw new IllegalArgumentException("Debe seleccionar un tipo de producto válido.");
    }

    @FXML
    public void venderProductoSeleccionado() {
        Producto seleccionado = tblProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Seleccione un producto de la tabla para realizar la venta.");
            return;
        }

        if (seleccionado.getEstado() == EstadoProducto.DESCONTINUADO) {
            mostrarAlerta("No se puede vender un producto descontinuado.");
            return;
        }

        if (seleccionado.getStock() <= 0) {
            mostrarAlerta("No hay stock disponible para realizar la venta.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Registrar venta");
        dialog.setHeaderText("Producto: " + seleccionado.getNombre() + " (" + seleccionado.getCodigo() + ")");
        dialog.setContentText("Cantidad a vender:");

        Optional<String> resultado = dialog.showAndWait();
        if (resultado.isEmpty()) {
            return;
        }

        try {
            int cantidad = Integer.parseInt(resultado.get().trim());
            seleccionado.vender(cantidad);
            productoRepository.actualizarStockYEstado(
                    seleccionado.getCodigo(),
                    seleccionado.getStock(),
                    seleccionado.getEstado()
            );
            cargarDatos();
            if (productoEnEdicion != null && productoEnEdicion.getCodigo().equalsIgnoreCase(seleccionado.getCodigo())) {
                cargarProductoEnFormulario(seleccionado);
            }
            mostrarInfo("Venta registrada. Total: $" + String.format("%.2f", seleccionado.calcularPrecioVenta() * cantidad));
        } catch (NumberFormatException e) {
            mostrarAlerta("Ingrese una cantidad numérica válida.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarAlerta(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error al actualizar el stock tras la venta: " + e.getMessage());
        }
    }

    @FXML
    public void eliminarProductoSeleccionado() {
        Producto seleccionado = tblProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Seleccione un producto para eliminar.");
            return;
        }

        if (!confirmarAccion("¿Desea eliminar el producto " + seleccionado.getCodigo() + " - " + seleccionado.getNombre() + "?")) {
            return;
        }

        try {
            productoRepository.eliminar(seleccionado.getCodigo());
            cargarDatos();
            limpiarFormularioProducto();
            mostrarInfo("Producto eliminado correctamente.");
        } catch (SQLException e) {
            mostrarError("Error al eliminar el producto: " + e.getMessage());
        }
    }

    @FXML
    public void buscarProductos() {
        try {
            String filtro = txtBuscar.getText();
            if (filtro == null || filtro.isBlank()) {
                listaProductos.setAll(productoRepository.listarTodos());
            } else {
                listaProductos.setAll(productoRepository.buscarPorCodigoONombre(filtro));
            }
        } catch (SQLException e) {
            mostrarError("Error al buscar productos: " + e.getMessage());
        }
    }

    @FXML
    public void limpiarFormularioProducto() {
        productoEnEdicion = null;
        txtCodigo.setDisable(false);
        cbTipoProducto.setDisable(false);
        txtCodigo.clear();
        txtNombre.clear();
        txtMarca.clear();
        txtPrecioBase.clear();
        txtStock.clear();
        cbEstado.setValue(EstadoProducto.DISPONIBLE);
        cbEstado.setDisable(true);
        cbProveedor.setValue(null);
        cbPlataforma.setValue(null);
        cbClasificacion.setValue(null);
        cbRareza.setValue(null);
        cbEdicion.setValue(null);
        lblPrecioVenta.setText("$0.00");
        tblProductos.getSelectionModel().clearSelection();
        actualizarCamposPorTipo();
    }

    private void cargarProductoEnFormulario(Producto producto) {
        productoEnEdicion = producto;
        txtCodigo.setText(producto.getCodigo());
        txtCodigo.setDisable(true);
        cbTipoProducto.setDisable(true);
        cbEstado.setDisable(false);

        txtNombre.setText(producto.getNombre());
        txtMarca.setText(producto.getMarcaOFranquicia());
        txtPrecioBase.setText(String.valueOf(producto.getPrecioBase()));
        txtStock.setText(String.valueOf(producto.getStock()));
        cbEstado.setValue(producto.getEstado());

        for (Proveedor p : listaProveedores) {
            if (p.getIdProveedor() == producto.getProveedor().getIdProveedor()) {
                cbProveedor.setValue(p);
                break;
            }
        }

        if (producto instanceof Videojuego vg) {
            cbTipoProducto.setValue("VIDEOJUEGO");
            actualizarCamposPorTipo();
            cbPlataforma.setValue(vg.getPlataforma());
            cbClasificacion.setValue(vg.getClasificacion());
        } else if (producto instanceof CartaColeccionable cc) {
            cbTipoProducto.setValue("CARTA");
            actualizarCamposPorTipo();
            cbRareza.setValue(cc.getRareza());
            cbEdicion.setValue(cc.getEdicion());
        }

        actualizarVistaPrecioVenta();
    }

    @FXML
    public void guardarProveedor() {
        String rut = txtRutProveedor.getText() != null ? txtRutProveedor.getText().trim() : "";
        String empresa = txtNombreEmpresa.getText() != null ? txtNombreEmpresa.getText().trim() : "";
        String telefono = txtTelefonoProveedor.getText() != null ? txtTelefonoProveedor.getText().trim() : "";
        String correo = txtCorreoProveedor.getText() != null ? txtCorreoProveedor.getText().trim() : "";

        if (rut.isBlank() || empresa.isBlank() || telefono.isBlank() || correo.isBlank()) {
            mostrarAlerta("Todos los campos del proveedor son obligatorios.");
            return;
        }

        try {
            if (proveedorRepository.existeRut(rut, null)) {
                mostrarAlerta("Ya existe un proveedor registrado con ese RUT.");
                return;
            }

            Proveedor proveedor = new Proveedor();
            proveedor.setRut(rut);
            proveedor.setNombreEmpresa(empresa);
            proveedor.setTelefono(telefono);
            proveedor.setCorreo(correo);

            proveedorRepository.guardar(proveedor);
            listaProveedores.setAll(proveedorRepository.listarTodos());
            txtRutProveedor.clear();
            txtNombreEmpresa.clear();
            txtTelefonoProveedor.clear();
            txtCorreoProveedor.clear();
            mostrarInfo("Proveedor registrado correctamente.");
        } catch (SQLException e) {
            mostrarError("Error al guardar el proveedor: " + e.getMessage());
        }
    }

    private double parsearPrecio(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El precio base es obligatorio.");
        }
        try {
            return Double.parseDouble(valor.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El precio base debe ser un número válido.");
        }
    }

    private int parsearStock(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El stock es obligatorio.");
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El stock debe ser un número entero válido.");
        }
    }

    private boolean confirmarAccion(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Confirmación");
        alert.setHeaderText(null);
        Optional<ButtonType> res = alert.showAndWait();
        return res.isPresent() && res.get() == ButtonType.YES;
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING, mensaje, ButtonType.OK);
        alert.setTitle("Validación");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK);
        alert.setTitle("Información");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR, mensaje, ButtonType.OK);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}