package sv.arrupe.arrupestore;

import sv.arrupe.arrupestore.dao.ProductoDAO;
import sv.arrupe.arrupestore.model.Producto;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import javax.swing.*;
import java.util.Optional;


public class MainController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtStock;
    @FXML private Label lblTotalUnidades;
    @FXML private Label lblValorInventario;
    @FXML private TextField txtBuscar;
    @FXML private Button btnEditar;


    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, Void> colEditar;

    private Producto seleccionado;


    private ProductoDAO dao = new ProductoDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(data.getValue().getId()).asObject());

        colNombre.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getNombre()));

        colPrecio.setCellValueFactory(data ->
                new javafx.beans.property.SimpleDoubleProperty(data.getValue().getPrecio()).asObject());

        colStock.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(data.getValue().getStock()).asObject());

        cargarDatos();
        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                seleccionado = newV;
                txtNombre.setText(newV.getNombre());
                txtPrecio.setText(String.valueOf(newV.getPrecio()));
                txtStock.setText(String.valueOf(newV.getStock()));
                btnEditar.setDisable(false);
            }
        });

    }

    private void cargarDatos() {
        ObservableList<Producto> lista = FXCollections.observableArrayList(dao.listar());
        tablaProductos.setItems(lista);
        double Inventario = dao.totalInventario();
        int Unidades = dao.totalUnidades();

        lblTotalUnidades.setText(String.valueOf(Unidades));
        lblValorInventario.setText(String.format("$%.2f", Inventario));
    }

    @FXML
    private void agregarProducto() {
        if (!Validacion()) return;
        Producto p = new Producto(
                txtNombre.getText(),
                Double.parseDouble(txtPrecio.getText()),
                Integer.parseInt(txtStock.getText())
        );

        dao.insertar(p);
        cargarDatos();
        LimpiarCampos();

    }
    @FXML
    private void editarProducto() {
        if (seleccionado == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Nada seleccionado");
            alert.setContentText("Selecciona un producto de la tabla para actualizar.");
            alert.showAndWait();
            return;
        }

        if (!Validacion()) return;

        Producto actualizado = new Producto(
                seleccionado.getId(),
                txtNombre.getText().trim(),
                Double.parseDouble(txtPrecio.getText().trim()),
                Integer.parseInt(txtStock.getText().trim())
        );

        dao.Editar(actualizado);
        cargarDatos();
        LimpiarCampos();
        seleccionado = null;
        btnEditar.setDisable(true);

    }
    @FXML
    private void eliminarProducto() {

        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Nada seleccionado");
            alert.setContentText("Selecciona un producto para eliminar.");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmación");
        confirm.setHeaderText("Confirmación antes de eliminar");
        confirm.setContentText("¿Seguro que deseas eliminar: " + seleccionado.getNombre() + "?");

        Optional<ButtonType> respuesta = confirm.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            dao.eliminar(seleccionado.getId());
            cargarDatos();
        }
    }

    private boolean Validacion(){
        String nombre = txtNombre.getText().trim();
        String precio = txtPrecio.getText().trim();
        String stock = txtStock.getText().trim();
        if(nombre.isBlank() || precio.isBlank() || stock.isBlank()){
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Error: Campos vacíos.");
            alert.setContentText("No puede dejar estos campos vacíos.");
            alert.showAndWait();
            return false;

        }else{
            if(!precio.matches("\\d+(\\.\\d+)?") || Double.parseDouble(precio) <= 0 ||
            !stock.matches("[1-9]\\d*")){
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Error: Campos inválidos.");
                alert.setContentText("No puede colocar números menores o iguales a 0 o texto.");
                alert.showAndWait();
                return false;
            }

        }
        return true;
    }

    private void LimpiarCampos(){
        txtPrecio.setText("");
        txtNombre.setText("");
        txtStock.setText("");
    }

    @FXML
    private void Buscar() {
        String q = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim();

        if (q.isEmpty()) {
            cargarDatos();
            return;
        }
        ObservableList<Producto> lista = FXCollections.observableArrayList(dao.buscador(q));
        tablaProductos.setItems(lista);
    }


}
