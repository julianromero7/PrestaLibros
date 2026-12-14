package com.example.demo.controlador;

import com.example.demo.dao.MaterialDAO;
import com.example.demo.dao.MaterialDAOBD;
import com.example.demo.dao.PrestamoDAOBD;
import com.example.demo.dao.SocioDAOBD;
import com.example.demo.modelo.Material;
import com.example.demo.modelo.MaterialNoDisponibleException;
import com.example.demo.modelo.Socio;
import com.example.demo.repository.MaterialRepository;
import com.example.demo.repository.PrestamoRepository;
import com.example.demo.repository.SocioRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MaterialController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Material> tablaMateriales;
    @FXML private TableColumn<Material, Number> colId;
    @FXML private TableColumn<Material, String> colTitulo;
    @FXML private TableColumn<Material, Number> colAnio;
    @FXML private TableColumn<Material, String> colTipo;
    @FXML private TableColumn<Material, String> colDisponible;

    private final MaterialDAO materialDao = new MaterialDAOBD();
    private final MaterialRepository repositorio = new MaterialRepository(materialDao);
    private final SocioRepository socioRepositorio = new SocioRepository(new SocioDAOBD());
    private final PrestamoRepository prestamoRepositorio =
            new PrestamoRepository(new PrestamoDAOBD(), materialDao);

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
        Material nuevo = abrirFormulario(null);
        if (nuevo != null) {
            try {
                repositorio.agregar(nuevo);
                cargarMateriales();
            } catch (SQLException e) {
                mostrarError("No se pudo guardar el material: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onEditar() {
        Material seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Debe seleccionar un material.");
            return;
        }
        Material editado = abrirFormulario(seleccionado);
        if (editado != null) {
            try {
                repositorio.actualizar(editado);
                cargarMateriales();
            } catch (SQLException e) {
                mostrarError("No se pudo actualizar el material: " + e.getMessage());
            }
        }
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

    @FXML
    private void onPrestar() {
        Material seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Debe seleccionar un material.");
            return;
        }
        try {
            List<Socio> socios = socioRepositorio.listar();
            if (socios.isEmpty()) {
                mostrarError("No hay socios registrados en la base de datos.");
                return;
            }
            ChoiceDialog<Socio> dialogo = new ChoiceDialog<>(socios.get(0), socios);
            dialogo.setTitle("Prestar material");
            dialogo.setHeaderText("Prestar \"" + seleccionado.getTitulo() + "\"");
            dialogo.setContentText("Socio:");
            Optional<Socio> socio = dialogo.showAndWait();
            if (socio.isPresent()) {
                prestamoRepositorio.prestar(seleccionado, socio.get());
                cargarMateriales();
                mostrarInfo("Préstamo registrado para " + socio.get().getNombre()
                        + ". Plazo de devolución: " + PrestamoRepository.DIAS_PLAZO + " días.");
            }
        } catch (MaterialNoDisponibleException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("No se pudo registrar el préstamo: " + e.getMessage());
        }
    }

    @FXML
    private void onDevolver() {
        Material seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Debe seleccionar un material.");
            return;
        }
        try {
            double multa = prestamoRepositorio.devolver(seleccionado);
            cargarMateriales();
            if (multa > 0) {
                mostrarInfo("Material devuelto con atraso. Multa: $" + (int) multa);
            } else {
                mostrarInfo("Material devuelto a tiempo. Sin multa.");
            }
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("No se pudo registrar la devolución: " + e.getMessage());
        }
    }

    @FXML
    private void onCalcularMulta() {
        Material seleccionado = tablaMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Debe seleccionar un material.");
            return;
        }
        TextInputDialog dialogo = new TextInputDialog("1");
        dialogo.setTitle("Calcular multa");
        dialogo.setHeaderText("Multa de \"" + seleccionado.getTitulo() + "\" ("
                + tipoDe(seleccionado) + ")");
        dialogo.setContentText("Días de atraso:");
        Optional<String> respuesta = dialogo.showAndWait();
        if (respuesta.isPresent()) {
            try {
                int dias = Integer.parseInt(respuesta.get().trim());
                if (dias < 0) {
                    mostrarError("Los días de atraso no pueden ser negativos.");
                    return;
                }
                double multa = seleccionado.calcularMulta(dias);
                mostrarInfo("Multa por " + dias + " día(s) de atraso: $" + (int) multa);
            } catch (NumberFormatException e) {
                mostrarError("Debe ingresar un número entero de días.");
            }
        }
    }

    private Material abrirFormulario(Material material) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/demo/formulario-view.fxml"));
            Scene escena = new Scene(loader.load());
            FormularioController controlador = loader.getController();
            if (material != null) {
                controlador.setMaterial(material);
            }
            Stage ventana = new Stage();
            ventana.setTitle(material == null ? "Agregar material" : "Editar material");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(escena);
            ventana.showAndWait();
            return controlador.getResultado();
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
            return null;
        }
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }
}