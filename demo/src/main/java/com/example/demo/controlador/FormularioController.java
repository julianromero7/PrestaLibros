package com.example.demo.controlador;

import com.example.demo.modelo.Dvd;
import com.example.demo.modelo.Libro;
import com.example.demo.modelo.Material;
import com.example.demo.modelo.Revista;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.Year;

public class FormularioController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtAutor;
    @FXML private TextField txtPaginas;
    @FXML private TextField txtNumero;
    @FXML private TextField txtMes;
    @FXML private TextField txtDuracion;
    @FXML private Node filaAutor;
    @FXML private Node filaPaginas;
    @FXML private Node filaNumero;
    @FXML private Node filaMes;
    @FXML private Node filaDuracion;

    private Material resultado;
    private int idExistente = 0;
    private boolean disponibleExistente = true;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Libro", "Revista", "Dvd");
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> mostrarCamposDe(nuevo));
        cmbTipo.setValue("Libro");
    }

    // Recibe el material seleccionado cuando se edita
    public void setMaterial(Material m) {
        idExistente = m.getId();
        disponibleExistente = m.isDisponible();
        txtTitulo.setText(m.getTitulo());
        txtAnio.setText(String.valueOf(m.getAnio()));

        if (m instanceof Libro l) {
            cmbTipo.setValue("Libro");
            txtAutor.setText(l.getAutor());
            txtPaginas.setText(String.valueOf(l.getPaginas()));
        } else if (m instanceof Revista r) {
            cmbTipo.setValue("Revista");
            txtNumero.setText(String.valueOf(r.getNumero()));
            txtMes.setText(r.getMes());
        } else if (m instanceof Dvd d) {
            cmbTipo.setValue("Dvd");
            txtDuracion.setText(String.valueOf(d.getDuracionMinutos()));
        }
        cmbTipo.setDisable(true);
    }

    // Devuelve el material ingresado, o null si se canceló
    public Material getResultado() {
        return resultado;
    }

    @FXML
    private void onGuardar() {
        try {
            String titulo = txtTitulo.getText().trim();
            if (titulo.isEmpty()) {
                throw new IllegalArgumentException("El título es obligatorio.");
            }
            int anio = leerPositivo(txtAnio, "El año");
            int actual = Year.now().getValue();
            if (anio < 1900 || anio > actual) {
                throw new IllegalArgumentException("El año debe estar entre 1900 y " + actual + ".");
            }

            switch (cmbTipo.getValue()) {
                case "Libro" -> {
                    String autor = txtAutor.getText().trim();
                    if (autor.isEmpty()) {
                        throw new IllegalArgumentException("El autor es obligatorio.");
                    }
                    int paginas = leerPositivo(txtPaginas, "Las páginas");
                    resultado = new Libro(idExistente, titulo, anio, disponibleExistente, autor, paginas);
                }
                case "Revista" -> {
                    int numero = leerPositivo(txtNumero, "El número");
                    String mes = txtMes.getText().trim();
                    if (mes.isEmpty()) {
                        throw new IllegalArgumentException("El mes es obligatorio.");
                    }
                    resultado = new Revista(idExistente, titulo, anio, disponibleExistente, numero, mes);
                }
                default -> {
                    int duracion = leerPositivo(txtDuracion, "La duración");
                    resultado = new Dvd(idExistente, titulo, anio, disponibleExistente, duracion);
                }
            }
            cerrar();
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onCancelar() {
        resultado = null;
        cerrar();
    }

    private int leerPositivo(TextField campo, String nombre) {
        try {
            int valor = Integer.parseInt(campo.getText().trim());
            if (valor <= 0) {
                throw new IllegalArgumentException(nombre + " debe ser mayor que 0.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número.");
        }
    }

    private void mostrarCamposDe(String tipo) {
        boolean libro = "Libro".equals(tipo);
        boolean revista = "Revista".equals(tipo);
        boolean dvd = "Dvd".equals(tipo);
        mostrar(filaAutor, libro);
        mostrar(filaPaginas, libro);
        mostrar(filaNumero, revista);
        mostrar(filaMes, revista);
        mostrar(filaDuracion, dvd);
    }

    private void mostrar(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    private void cerrar() {
        ((Stage) txtTitulo.getScene().getWindow()).close();
    }
}