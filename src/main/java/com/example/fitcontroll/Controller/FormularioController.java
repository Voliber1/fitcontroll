package com.example.fitcontroll.controller;

import com.example.fitcontroll.dao.PersistenciaException;
import com.example.fitcontroll.model.EstadoMembresia;
import com.example.fitcontroll.model.Membresia;
import com.example.fitcontroll.model.MembresiaClases;
import com.example.fitcontroll.model.MembresiaMusculacion;
import com.example.fitcontroll.model.MembresiaPersonal;
import com.example.fitcontroll.model.Socio;
import com.example.fitcontroll.model.Validador;
import com.example.fitcontroll.repository.GimnasioRepository;
import com.example.fitcontroll.repository.ReglaNegocioException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<EstadoMembresia> cmbEstado;

    @FXML private ToggleGroup grupoSocio;
    @FXML private RadioButton rbSocioExistente;
    @FXML private RadioButton rbSocioNuevo;
    @FXML private ComboBox<Socio> cmbSocio;
    @FXML private GridPane panelSocioNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    @FXML private GridPane panelMusculacion;
    @FXML private ComboBox<String> cmbHorario;
    @FXML private CheckBox chkCasillero;
    @FXML private GridPane panelClases;
    @FXML private ComboBox<String> cmbDisciplina;
    @FXML private TextField txtClases;
    @FXML private GridPane panelPersonal;
    @FXML private TextField txtSesiones;
    @FXML private ComboBox<String> cmbNivel;

    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    private GimnasioRepository repositorio;
    private Membresia enEdicion;
    private boolean guardado;
    private String mensajeResultado;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(
                MembresiaMusculacion.TIPO, MembresiaClases.TIPO, MembresiaPersonal.TIPO));
        cmbHorario.setItems(FXCollections.observableArrayList(MembresiaMusculacion.HORARIOS));
        cmbDisciplina.setItems(FXCollections.observableArrayList(MembresiaClases.DISCIPLINAS));
        cmbNivel.setItems(FXCollections.observableArrayList(MembresiaPersonal.NIVELES));

        cmbTipo.valueProperty().addListener((obs, antes, ahora) -> actualizarCamposPorTipo());
        grupoSocio.selectedToggleProperty().addListener((obs, antes, ahora) -> actualizarSeccionSocio());

        actualizarCamposPorTipo();
        actualizarSeccionSocio();
    }

    public void setDatos(GimnasioRepository repositorio, Membresia membresia) {
        this.repositorio = repositorio;
        this.enEdicion = membresia;

        cmbSocio.setItems(FXCollections.observableArrayList(repositorio.obtenerSocios()));
        if (cmbSocio.getItems().isEmpty()) {
            rbSocioNuevo.setSelected(true);
        }

        if (membresia == null) {
            cmbEstado.setItems(FXCollections.observableArrayList(EstadoMembresia.inicial()));
            cmbEstado.setValue(EstadoMembresia.inicial());
            cmbEstado.setDisable(true);
            txtCodigo.setText(sugerirCodigo());
        } else {
            cargarEnFormulario(membresia);
        }
    }

    private void cargarEnFormulario(Membresia membresia) {
        lblTitulo.setText("Editar membresía " + membresia.getCodigo());
        btnGuardar.setText("Guardar cambios");

        cmbTipo.setValue(membresia.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(membresia.getCodigo());
        txtCodigo.setEditable(false);
        txtCodigo.setDisable(true);
        txtDuracion.setText(String.valueOf(membresia.getDuracionMeses()));

        cmbEstado.setItems(FXCollections.observableArrayList(repositorio.estadosPermitidos(membresia)));
        cmbEstado.setValue(membresia.getEstado());

        rbSocioExistente.setSelected(true);
        cmbSocio.setValue(membresia.getSocio());

        if (membresia instanceof MembresiaMusculacion musculacion) {
            cmbHorario.setValue(musculacion.getHorario());
            chkCasillero.setSelected(musculacion.isCasillero());
        } else if (membresia instanceof MembresiaClases clases) {
            cmbDisciplina.setValue(clases.getDisciplina());
            txtClases.setText(String.valueOf(clases.getClasesPorSemana()));
        } else if (membresia instanceof MembresiaPersonal personal) {
            txtSesiones.setText(String.valueOf(personal.getSesionesPorMes()));
            cmbNivel.setValue(personal.getNivel());
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            Membresia membresia = construirMembresia();
            if (enEdicion == null) {
                repositorio.registrar(membresia);
                mensajeResultado = "Membresía " + membresia.getCodigo() + " registrada.";
            } else {
                repositorio.actualizar(enEdicion, membresia);
                mensajeResultado = "Membresía " + membresia.getCodigo() + " actualizada.";
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException | ReglaNegocioException e) {
            lblError.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private Membresia construirMembresia() {
        String tipo = Validador.texto(cmbTipo.getValue(), "Tipo");
        String codigo = (enEdicion != null) ? enEdicion.getCodigo() : Validador.codigo(txtCodigo.getText());
        int duracion = Validador.entero(txtDuracion.getText(), "Duración (meses)");
        EstadoMembresia estado = Validador.opcion(cmbEstado.getValue(), "Estado");
        Socio socio = obtenerSocio();

        return switch (tipo) {
            case MembresiaMusculacion.TIPO -> new MembresiaMusculacion(codigo, socio, duracion, estado,
                    cmbHorario.getValue(), chkCasillero.isSelected());
            case MembresiaClases.TIPO -> new MembresiaClases(codigo, socio, duracion, estado,
                    cmbDisciplina.getValue(), Validador.entero(txtClases.getText(), "Clases por semana"));
            case MembresiaPersonal.TIPO -> new MembresiaPersonal(codigo, socio, duracion, estado,
                    Validador.entero(txtSesiones.getText(), "Sesiones al mes"), cmbNivel.getValue());
            default -> throw new IllegalArgumentException("Tipo: selecciona una opción de la lista.");
        };
    }

    private Socio obtenerSocio() {
        if (rbSocioNuevo.isSelected()) {
            String rut = Validador.rut(txtRut.getText());
            if (repositorio.existeSocio(rut)) {
                throw new IllegalArgumentException("RUT: ese socio ya está registrado; selecciónalo en la lista.");
            }
            return new Socio(rut, txtNombre.getText(), txtTelefono.getText());
        }
        Socio socio = cmbSocio.getValue();
        if (socio == null) {
            throw new IllegalArgumentException("Socio: selecciona un socio registrado o registra uno nuevo.");
        }
        return socio;
    }

    private void actualizarCamposPorTipo() {
        String tipo = cmbTipo.getValue();
        panelMusculacion.setDisable(!MembresiaMusculacion.TIPO.equals(tipo));
        panelClases.setDisable(!MembresiaClases.TIPO.equals(tipo));
        panelPersonal.setDisable(!MembresiaPersonal.TIPO.equals(tipo));
    }

    private void actualizarSeccionSocio() {
        boolean nuevo = rbSocioNuevo.isSelected();
        cmbSocio.setDisable(nuevo);
        panelSocioNuevo.setDisable(!nuevo);
    }

    private String sugerirCodigo() {
        int numero = 1;
        while (repositorio.existeCodigo(String.format("FC-%04d", numero))) {
            numero++;
        }
        return String.format("FC-%04d", numero);
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }
}