package cl.duoc.demo_tattoo.controller;

import cl.duoc.demo_tattoo.model.Tatuaje;
import cl.duoc.demo_tattoo.model.TatuajeCaricatura;
import cl.duoc.demo_tattoo.model.TatuajeCoverUp;
import cl.duoc.demo_tattoo.model.TatuajeRealista;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Optional;

public class MainController {

    private static final String TIPO_REALISTA = "Realista";
    private static final String TIPO_CARICATURA = "Caricatura";
    private static final String TIPO_COVER_UP = "Cover-Up";

    @FXML private TextField txtIdTatuaje;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtZonaCorporal;
    @FXML private DatePicker dpFechaRegistro;
    @FXML private TextField txtCantidadSesiones;
    @FXML private ComboBox<String> cmbTipoTatuaje;
    @FXML private CheckBox chkConColor;
    @FXML private CheckBox chkNecesitaOtraSesion;
    @FXML private TextField txtPrecioProximaSesion;

    @FXML private VBox boxRealista;

    @FXML private VBox boxCaricatura;
    @FXML private ComboBox<Integer> cmbNivelDetalle;

    @FXML private VBox boxCoverUp;
    @FXML private TextField txtTatuajePorCubrir;

    @FXML private Label lblPrecioResultado;
    @FXML private Label lblMensaje;

    @FXML private TableView<Tatuaje> tblTatuajes;
    @FXML private TableColumn<Tatuaje, String> colId;
    @FXML private TableColumn<Tatuaje, String> colTipo;
    @FXML private TableColumn<Tatuaje, String> colDescripcion;
    @FXML private TableColumn<Tatuaje, String> colZona;
    @FXML private TableColumn<Tatuaje, LocalDate> colFecha;
    @FXML private TableColumn<Tatuaje, Integer> colSesiones;
    @FXML private TableColumn<Tatuaje, String> colColor;
    @FXML private TableColumn<Tatuaje, String> colProximaSesion;
    @FXML private TableColumn<Tatuaje, String> colEstado;
    @FXML private TableColumn<Tatuaje, String> colDetalleCoverUp;
    @FXML private TableColumn<Tatuaje, Integer> colPrecio;

    private final ObservableList<Tatuaje> tatuajesRegistrados = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        dpFechaRegistro.setValue(LocalDate.now());

        cmbTipoTatuaje.setItems(FXCollections.observableArrayList(
                TIPO_REALISTA,
                TIPO_CARICATURA,
                TIPO_COVER_UP
        ));
        cmbTipoTatuaje.setValue(TIPO_REALISTA);

        cmbNivelDetalle.setItems(FXCollections.observableArrayList(1, 2, 3));
        cmbNivelDetalle.setValue(1);

        txtPrecioProximaSesion.setDisable(true);
        chkNecesitaOtraSesion.selectedProperty().addListener((obs, oldVal, isSelected) -> {
            txtPrecioProximaSesion.setDisable(!isSelected);
            if (!isSelected) {
                txtPrecioProximaSesion.clear();
            }
        });

        configurarColumnasTabla();
        tblTatuajes.setItems(tatuajesRegistrados);

        cmbTipoTatuaje.valueProperty().addListener((obs, oldVal, newVal) -> actualizarVisibilidadCampos(newVal));
        actualizarVisibilidadCampos(TIPO_REALISTA);
    }

    private void configurarColumnasTabla() {
        colId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getIdTatuaje()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getClass().getSimpleName()));
        colDescripcion.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescripcion()));
        colZona.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getZonaCorporal()));
        colFecha.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getFechaRegistro()));
        colSesiones.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getCantidadDeSesiones()).asObject());
        colColor.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().isConColor() ? "Con color" : "Sin color"));
        colProximaSesion.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTextoProximaSesion()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombreEstado()));
        colDetalleCoverUp.setCellValueFactory(cell -> new SimpleStringProperty(obtenerDetalleCoverUp(cell.getValue())));
        colPrecio.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().calcularPrecio()).asObject());
    }

    private String obtenerDetalleCoverUp(Tatuaje tatuaje) {
        if (tatuaje instanceof TatuajeCoverUp coverUp) {
            return coverUp.getTatuajePorCubrir();
        }
        return "—";
    }

    private void actualizarVisibilidadCampos(String tipo) {
        boolean esRealista = TIPO_REALISTA.equals(tipo);
        boolean esCaricatura = TIPO_CARICATURA.equals(tipo);
        boolean esCoverUp = TIPO_COVER_UP.equals(tipo);

        boxRealista.setVisible(esRealista);
        boxRealista.setManaged(esRealista);

        boxCaricatura.setVisible(esCaricatura);
        boxCaricatura.setManaged(esCaricatura);

        boxCoverUp.setVisible(esCoverUp);
        boxCoverUp.setManaged(esCoverUp);
    }

    @FXML
    private void onRegistrarCotizar() {
        try {
            String id = validarIdUnico(txtIdTatuaje.getText());
            String descripcion = txtDescripcion.getText();
            String zona = txtZonaCorporal.getText();
            LocalDate fecha = dpFechaRegistro.getValue();
            int sesiones = parsearEntero(txtCantidadSesiones.getText(), "La cantidad de sesiones debe ser un número entero.");
            String tipo = cmbTipoTatuaje.getValue();
            boolean conColor = chkConColor.isSelected();
            boolean necesitaOtra = chkNecesitaOtraSesion.isSelected();
            int precioProxima = 0;

            if (necesitaOtra) {
                precioProxima = parsearEntero(
                        txtPrecioProximaSesion.getText(),
                        "El precio de la próxima sesión debe ser un número entero válido."
                );
            }

            Tatuaje nuevoTatuaje = construirTatuaje(
                    tipo, id, descripcion, zona, fecha, sesiones, conColor, necesitaOtra, precioProxima
            );
            int precio = nuevoTatuaje.calcularPrecio();

            tatuajesRegistrados.add(nuevoTatuaje);
            lblPrecioResultado.setText("Precio calculado: $" + precio);
            if (nuevoTatuaje.isNecesitaOtraSesion()) {
                lblMensaje.setText("Tatuaje registrado. Próxima sesión marcada por $" + nuevoTatuaje.getPrecioProximaSesion() + ".");
            } else {
                lblMensaje.setText("Tatuaje registrado y cotizado correctamente.");
            }
        } catch (IllegalArgumentException e) {
            lblMensaje.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void onMarcarEnProceso() {
        cambiarEstadoSeleccionado(Tatuaje.EN_PROCESO);
    }

    @FXML
    private void onMarcarFinalizado() {
        cambiarEstadoSeleccionado(Tatuaje.FINALIZADO);
    }

    private void cambiarEstadoSeleccionado(int nuevoEstado) {
        Tatuaje seleccionado = tblTatuajes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Selecciona un tatuaje en la tabla para cambiar su estado.");
            return;
        }

        try {
            seleccionado.setEstado(nuevoEstado);
            tblTatuajes.refresh();
            lblMensaje.setText("Tatuaje " + seleccionado.getIdTatuaje() + " actualizado a " + seleccionado.getNombreEstado() + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            lblMensaje.setText("Error: " + e.getMessage());
        }
    }

    private String validarIdUnico(String idIngresado) {
        if (idIngresado == null || idIngresado.isBlank()) {
            throw new IllegalArgumentException("El ID del tatuaje no puede estar vacío.");
        }
        String idLimpio = idIngresado.trim();

        boolean existe = tatuajesRegistrados.stream()
                .anyMatch(t -> t.getIdTatuaje() != null && t.getIdTatuaje().equalsIgnoreCase(idLimpio));

        if (existe) {
            txtIdTatuaje.requestFocus();
            txtIdTatuaje.selectAll();
            throw new IllegalArgumentException("Ya existe un tatuaje con el ID '" + idLimpio + "'. Ingresa otro ID.");
        }
        return idLimpio;
    }

    @FXML
    private void onEliminar() {
        Tatuaje seleccionado = tblTatuajes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Selecciona un tatuaje en la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar tatuaje " + seleccionado.getIdTatuaje());
        confirmacion.setContentText("¿Deseas eliminar '" + seleccionado.getDescripcion() + "' de la lista?");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            tatuajesRegistrados.remove(seleccionado);
            tblTatuajes.getSelectionModel().clearSelection();
            lblMensaje.setText("Tatuaje " + seleccionado.getIdTatuaje() + " eliminado.");
        }
    }

    private Tatuaje construirTatuaje(String tipo,
                                     String id,
                                     String descripcion,
                                     String zona,
                                     LocalDate fecha,
                                     int sesiones,
                                     boolean conColor,
                                     boolean necesitaOtra,
                                     int precioProxima) {
        if (TIPO_REALISTA.equals(tipo)) {
            return new TatuajeRealista(id, descripcion, zona, fecha, sesiones, conColor, necesitaOtra, precioProxima);
        }

        if (TIPO_CARICATURA.equals(tipo)) {
            Integer nivel = cmbNivelDetalle.getValue();
            if (nivel == null) {
                throw new IllegalArgumentException("Debes seleccionar un nivel de detalle.");
            }
            return new TatuajeCaricatura(id, descripcion, zona, fecha, sesiones, conColor, necesitaOtra, precioProxima, nivel);
        }

        if (TIPO_COVER_UP.equals(tipo)) {
            String tatuajeCubrir = txtTatuajePorCubrir.getText();
            return new TatuajeCoverUp(id, descripcion, zona, fecha, sesiones, conColor, necesitaOtra, precioProxima, tatuajeCubrir);
        }

        throw new IllegalArgumentException("Tipo de tatuaje no válido.");
    }

    private int parsearEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    @FXML
    private void onLimpiar() {
        txtIdTatuaje.clear();
        txtDescripcion.clear();
        txtZonaCorporal.clear();
        dpFechaRegistro.setValue(LocalDate.now());
        txtCantidadSesiones.clear();
        chkConColor.setSelected(false);
        chkNecesitaOtraSesion.setSelected(false);
        txtPrecioProximaSesion.clear();
        txtPrecioProximaSesion.setDisable(true);
        cmbNivelDetalle.setValue(1);
        txtTatuajePorCubrir.clear();
        lblPrecioResultado.setText("Precio calculado: $0");
        lblMensaje.setText("Campos limpiados.");
    }
}