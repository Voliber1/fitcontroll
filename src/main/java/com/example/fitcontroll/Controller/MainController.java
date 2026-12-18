package com.example.fitcontroll.controller;

import com.example.fitcontroll.App;
import com.example.fitcontroll.dao.PersistenciaException;
import com.example.fitcontroll.model.Congelable;
import com.example.fitcontroll.model.EstadoMembresia;
import com.example.fitcontroll.model.Membresia;
import com.example.fitcontroll.model.MembresiaClases;
import com.example.fitcontroll.model.MembresiaMusculacion;
import com.example.fitcontroll.model.MembresiaPersonal;
import com.example.fitcontroll.repository.GimnasioRepository;
import com.example.fitcontroll.repository.ReglaNegocioException;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private static final Locale CHILE = Locale.forLanguageTag("es-CL");
    private static final String TODOS_LOS_TIPOS = "Todos los tipos";

    private static final PseudoClass FILA_PENDIENTE = PseudoClass.getPseudoClass("pendiente");
    private static final PseudoClass FILA_ACTIVA = PseudoClass.getPseudoClass("activa");
    private static final PseudoClass FILA_FINALIZADA = PseudoClass.getPseudoClass("finalizada");

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<Membresia> tblMembresias;
    @FXML private TableColumn<Membresia, String> colCodigo;
    @FXML private TableColumn<Membresia, String> colTipo;
    @FXML private TableColumn<Membresia, String> colSocio;
    @FXML private TableColumn<Membresia, EstadoMembresia> colEstado;
    @FXML private TableColumn<Membresia, Integer> colDuracion;
    @FXML private TableColumn<Membresia, String> colCongelable;
    @FXML private TableColumn<Membresia, String> colValor;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;

    private GimnasioRepository repositorio;

    private final ObservableList<Membresia> membresias = FXCollections.observableArrayList();
    private FilteredList<Membresia> membresiasFiltradas;

    @FXML
    private void initialize() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS_LOS_TIPOS,
                MembresiaMusculacion.TIPO, MembresiaClases.TIPO, MembresiaPersonal.TIPO));
        cmbFiltroTipo.setValue(TODOS_LOS_TIPOS);

        configurarColumnas();

        membresiasFiltradas = new FilteredList<>(membresias, m -> true);
        SortedList<Membresia> ordenadas = new SortedList<>(membresiasFiltradas);
        ordenadas.comparatorProperty().bind(tblMembresias.comparatorProperty());
        tblMembresias.setItems(ordenadas);
        tblMembresias.setPlaceholder(new Label("No hay membresías para mostrar."));

        txtBuscar.textProperty().addListener((obs, antes, ahora) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, antes, ahora) -> aplicarFiltro());

        configurarFilas();
        actualizarIndicadores();
    }

    public void setRepositorio(GimnasioRepository repositorio) {
        this.repositorio = repositorio;
        recargarDesdeAlmacenamiento();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocio().toString()));
        colEstado.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEstado()));
        colDuracion.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getDuracionMeses()).asObject());
        colCongelable.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof Congelable congelable
                        ? congelable.descripcionCongelamiento()
                        : "No permite"));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(
                formatearPesos(repositorio.valorCalculado(c.getValue()))));
    }

    private void configurarFilas() {
        tblMembresias.setRowFactory(tabla -> {
            TableRow<Membresia> fila = new TableRow<>() {
                @Override
                protected void updateItem(Membresia membresia, boolean vacia) {
                    super.updateItem(membresia, vacia);
                    EstadoMembresia estado = (vacia || membresia == null) ? null : membresia.getEstado();
                    pseudoClassStateChanged(FILA_PENDIENTE, estado == EstadoMembresia.PENDIENTE_PAGO);
                    pseudoClassStateChanged(FILA_ACTIVA, estado == EstadoMembresia.ACTIVA);
                    pseudoClassStateChanged(FILA_FINALIZADA, estado == EstadoMembresia.FINALIZADA);
                }
            };
            fila.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !fila.isEmpty()) {
                    onEditar();
                }
            });
            return fila;
        });
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Membresia seleccionada = tblMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Selecciona una membresía de la tabla para editarla.", true);
            return;
        }
        try {
            repositorio.verificarModificable(seleccionada);
            abrirFormulario(seleccionada);
        } catch (ReglaNegocioException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onEliminar() {
        Membresia seleccionada = tblMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Selecciona una membresía de la tabla para eliminarla.", true);
            return;
        }
        try {
            repositorio.verificarModificable(seleccionada);

            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.initOwner(tblMembresias.getScene().getWindow());
            confirmacion.setTitle("Eliminar membresía");
            confirmacion.setHeaderText("¿Eliminar la membresía " + seleccionada.getCodigo() + "?");
            confirmacion.setContentText(seleccionada.getTipo() + " de " + seleccionada.getSocio().getNombre()
                    + ". Esta acción no se puede deshacer.");
            aplicarEstilos(confirmacion.getDialogPane().getStylesheets());

            Optional<ButtonType> respuesta = confirmacion.showAndWait();
            if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
                mostrarMensaje("Eliminación cancelada.", false);
                return;
            }
            repositorio.eliminar(seleccionada);
            refrescarTabla();
            mostrarMensaje("Membresía " + seleccionada.getCodigo() + " eliminada.", false);
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onRecargar() {
        recargarDesdeAlmacenamiento();
    }

    private void abrirFormulario(Membresia membresia) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("formulario.fxml"));
            Parent raiz = loader.load();

            FormularioController formulario = loader.getController();
            formulario.setDatos(repositorio, membresia);

            Scene escena = new Scene(raiz);
            aplicarEstilos(escena.getStylesheets());

            Stage ventana = new Stage();
            ventana.setTitle(membresia == null ? "Nueva membresía" : "Editar " + membresia.getCodigo());
            ventana.initOwner(tblMembresias.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setScene(escena);
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                refrescarTabla();
                mostrarMensaje(formulario.getMensajeResultado(), false);
            }
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario.", true);
        }
    }

    private void recargarDesdeAlmacenamiento() {
        try {
            repositorio.cargar();
            refrescarTabla();
            mostrarMensaje(membresias.size() + " membresías cargadas desde la base de datos.", false);
        } catch (PersistenciaException e) {
            membresias.clear();
            actualizarIndicadores();
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void refrescarTabla() {
        membresias.setAll(repositorio.obtenerMembresias());
        tblMembresias.refresh();
        actualizarIndicadores();
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();
        membresiasFiltradas.setPredicate(m -> coincideTipo(m, tipo) && coincideTexto(m, texto));
    }

    private boolean coincideTipo(Membresia membresia, String tipo) {
        return tipo == null || TODOS_LOS_TIPOS.equals(tipo) || membresia.getTipo().equals(tipo);
    }

    private boolean coincideTexto(Membresia membresia, String texto) {
        return texto.isEmpty()
                || membresia.getCodigo().toLowerCase().contains(texto)
                || membresia.getSocio().getNombre().toLowerCase().contains(texto)
                || membresia.getSocio().getRut().toLowerCase().contains(texto);
    }

    private void actualizarIndicadores() {
        List<Membresia> todas = repositorio == null ? List.of() : repositorio.obtenerMembresias();
        double total = repositorio == null ? 0 : repositorio.sumarValores(todas);
        lblCantidad.setText("Membresías registradas: " + todas.size());
        lblTotal.setText("Suma de costos: " + formatearPesos(total));
    }

    private String formatearPesos(double monto) {
        return String.format(CHILE, "$%,.0f", monto);
    }

    private void aplicarEstilos(ObservableList<String> hojas) {
        hojas.add(App.class.getResource(App.HOJA_ESTILOS).toExternalForm());
    }

    private void mostrarMensaje(String texto, boolean error) {
        lblMensaje.setText(texto);
        lblMensaje.getStyleClass().removeAll("mensaje-ok", "mensaje-error");
        lblMensaje.getStyleClass().add(error ? "mensaje-error" : "mensaje-ok");
    }
}