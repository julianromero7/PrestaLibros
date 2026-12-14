package com.example.demo.controlador;

import com.example.demo.dao.MaterialDAOBD;
import com.example.demo.modelo.Material;
import com.example.demo.repository.MaterialRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.Optional;

public class MaterialController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Material> tablaMateriales;
    @FXML private TableColumn<Material, Number> colId;
    @FXML private TableColumn<Material, String> colTitulo;
    @FXML private TableColumn<Material, Number> colAnio;
    @FXML private TableColumn<Material, String> colTipo;
    @FXML private TableColumn<Material, String> colDisponible;

    private final MaterialRepository repositorio = new MaterialRepository(new MaterialDAOBD());
    private final ObservableList<Material> materiales = FXCollections.observableArrayList();
    private FilteredList<Material> filtrados;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colAnio.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAnio()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(tipoDe(c.getValue())));
        colDisponible.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().isDisponible() ? "Sí" : "No"));

        filtrados = new FilteredList<>(materiales, m -> true);
        SortedList<Material> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaMateriales.comparatorProperty());
        tablaMateriales.setItems(ordenados);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            String criterio = nuevo.toLowerCase().trim();
            filtrados.setPredicate(m -> criterio.isEmpty()
                    || m.getTitulo().toLowerCase().contains(criterio)
                    || tipoDe(m).toLowerCase().contains(criterio)
                    || String.valueOf(m.getAnio()).contains(criterio));
        });

        cargarMateriales();
    }

    private void cargarMateriales() {
        try {
            materiales.setAll(repositorio.listar());
        } catch (SQLException e) {
            mostrarError("No se pudo cargar el material: " + e.getMessage());
        }
    }

    private String tipoDe(Material m) {
        return m.getClass().getSimpleName();
    }

    @FXML
    private void onAgregar() {
        mostrarInfo("El formulario de agregar se construye en el siguiente paso.");
    }

    @FXML
    private void onEditar() {
        Material seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Debe seleccionar un material.");
            return;
        }
        mostrarInfo("El formulario de editar se construye en el siguiente paso.");
    }

    @FXML
    private void onEliminar() {
        Material seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Debe seleccionar un material.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar \"" + seleccionado.getTitulo() + "\"?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                repositorio.eliminar(seleccionado.getId());
                cargarMateriales();
            } catch (SQLException e) {
                mostrarError("No se pudo eliminar. Puede tener préstamos asociados. " + e.getMessage());
            }
        }
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }
}