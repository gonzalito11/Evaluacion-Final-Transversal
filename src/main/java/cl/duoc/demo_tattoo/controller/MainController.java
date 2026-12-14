package cl.duoc.demo_tattoo.controller;

import cl.duoc.demo_tattoo.model.*;
import cl.duoc.demo_tattoo.repository.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import cl.duoc.demo_tattoo.dao.PersistenciaException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {

    private final ClienteRepository clientes;
    private final TatuajeRepository tatuajes;

    public MainController(ClienteRepository clientes, TatuajeRepository tatuajes) {
        this.clientes = clientes;
        this.tatuajes = tatuajes;
    }
    private final ObservableList<Tatuaje> datosTabla = FXCollections.observableArrayList();
    private final NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    private Tatuaje editado;
    private boolean cargando;

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtRut, txtNombre, txtApellido, txtTelefono, txtCorreo;
    @FXML private TextField txtId, txtDescripcion, txtZona, txtEstimadas, txtSesiones;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<String> cmbEstado, cmbRealismo, cmbReferencia, cmbEstilo, cmbDificultad;
    @FXML private CheckBox chkOtraSesion, chkColor, chkPersonalizado, chkAclarado;
    @FXML private ToggleGroup tipos, tamanos;
    @FXML private ToggleButton btnRealista, btnCaricatura, btnCoverUp, btnPequeno, btnMediano, btnGrande;
    @FXML private VBox panelRealista, panelCaricatura, panelCoverUp;
    @FXML private TextField txtTatuajeAnterior, txtRecargoColor, txtRecargoTamano, txtRecargoEspecifico, txtRecargoSesiones, txtBuscar;
    @FXML private Label lblEspecifico, lblPrecioBase, lblRecargos, lblPrecioFinal, lblCantidad, lblTotal, lblMensaje;
    @FXML private Button btnRegistrar;
    @FXML private TableView<Tatuaje> tablaTatuajes;
    @FXML private TableColumn<Tatuaje, String> colId, colRut, colCliente, colTipo,
            colDescripcion, colZona, colSesionesRealizadas, colSesionesPendientes,
            colOtraSesion, colEstado, colPrecio;

    private static class ValidacionException extends RuntimeException {
        private final String campo;
        private final Control foco;

        ValidacionException(String campo, String mensaje, Control foco) {
            super(mensaje);
            this.campo = campo;
            this.foco = foco;
        }
    }

    @FXML
    private void initialize() {
        formatoCLP.setMaximumFractionDigits(0);

        cmbEstado.getItems().setAll("Cotizado", "Agendado", "En proceso", "Finalizado", "Cancelado");
        cmbRealismo.getItems().setAll("Bajo", "Medio", "Alto");
        cmbReferencia.getItems().setAll("Persona", "Animal", "Paisaje", "Objeto");
        cmbEstilo.getItems().setAll("Anime", "Cartoon", "Cómic");
        cmbDificultad.getItems().setAll("Baja", "Media", "Alta");

        cargarClientesEnCombo();
        configurarTabla();
        configurarEventos();
        limpiar();
        refrescar();
    }

    private void cargarClientesEnCombo() {
        try {
            cmbCliente.setItems(FXCollections.observableArrayList(clientes.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarErrorGeneral("Error al cargar clientes", e.getMessage());
        }
    }

    private void configurarTabla() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdTatuaje()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente().getRut()
        ));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente().getNombreCompleto()
        ));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoTatuaje()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDescripcion()
        ));
        colZona.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getZonaCorporal()
        ));
        colSesionesRealizadas.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(c.getValue().getCantidadSesionesRealizadas())
        ));
        colSesionesPendientes.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(calcularSesionesPendientes(c.getValue()))
        ));
        colOtraSesion.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getTextoProximaSesion()
        ));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreEstado()));
        colEstado.setCellFactory(c -> new TableCell<Tatuaje, String>() {
            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);
                setText(empty ? null : estado);
                setStyle("");
                if (!empty && estado != null) {
                    String color = switch (estado) {
                        case "Cotizado" -> "#E8BE68";
                        case "Agendado" -> "#8DB8F2";
                        case "En proceso" -> "#D6A3F5";
                        case "Finalizado" -> "#8DD3A5";
                        default -> "#E1847D";
                    };
                    setStyle("-fx-text-fill: " + color + ";");
                }
            }
        });
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(dinero(c.getValue().calcularPrecio())));

        tablaTatuajes.setItems(datosTabla);
        tablaTatuajes.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
    }

    private int calcularSesionesPendientes(Tatuaje tatuaje) {
        return Math.max(0, tatuaje.getCantidadSesionesEstimadas() - tatuaje.getCantidadSesionesRealizadas());
    }

    private void configurarEventos() {
        txtBuscar.textProperty().addListener((o, a, b) -> refrescar());
        cmbCliente.valueProperty().addListener((o, a, b) -> cargarCliente(b));
        tipos.selectedToggleProperty().addListener((o, a, b) -> {
            if (b == null) {
                if (a != null) {
                    tipos.selectToggle(a);
                }
                return;
            }
            if (!cargando) {
                txtRecargoEspecifico.setText("0");
                actualizarTipo();
            }
        });
        tamanos.selectedToggleProperty().addListener((o, a, b) -> {
            if (b == null && a != null) {
                tamanos.selectToggle(a);
            }
            if (!cargando) {
                invalidarCotizacion();
            }
        });
        chkColor.selectedProperty().addListener((o, a, b) -> {
            if (!cargando) {
                boolean activo = Boolean.TRUE.equals(b);
                txtRecargoColor.setText(activo ? "10000" : "0");
                txtRecargoColor.setDisable(!activo);
                invalidarCotizacion();
            }
        });
        for (CheckBox opcion : List.of(chkPersonalizado, chkAclarado)) {
            opcion.selectedProperty().addListener((o, a, b) -> {
                if (!cargando) invalidarCotizacion();
            });
        }
        for (TextField campo : List.of(txtRecargoColor, txtRecargoTamano,
                txtRecargoEspecifico, txtRecargoSesiones)) {
            campo.textProperty().addListener((o, a, b) -> {
                if (!cargando) invalidarCotizacion();
            });
        }
    }

    @FXML
    private void nuevoCliente() {
        cmbCliente.getSelectionModel().clearSelection();
        txtRut.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtRut.requestFocus();
        setMensaje("Ingresa los datos del nuevo cliente.", "aviso-info");
    }

    private void cargarCliente(Cliente cliente) {
        if (cliente == null) {
            return;
        }
        txtRut.setText(cliente.getRut());
        txtNombre.setText(cliente.getNombre());
        txtApellido.setText(cliente.getApellido());
        txtTelefono.setText(cliente.getTelefono());
        txtCorreo.setText(cliente.getCorreo());
    }

    private void actualizarTipo() {
        boolean esCaricatura = tipos.getSelectedToggle() == btnCaricatura;
        boolean esCoverUp = tipos.getSelectedToggle() == btnCoverUp;
        boolean esRealista = !esCaricatura && !esCoverUp;

        configurarPanel(panelRealista, esRealista);
        configurarPanel(panelCaricatura, esCaricatura);
        configurarPanel(panelCoverUp, esCoverUp);


        if (esCaricatura) {
            lblEspecifico.setText("Recargo por diseño personalizado ($)");
        } else if (esCoverUp) {
            lblEspecifico.setText("Precio aclarado previo ($)");
        } else {
            lblEspecifico.setText("Recargo por realismo ($)");
        }
        invalidarCotizacion();
    }

    private void configurarPanel(VBox panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
        panel.setDisable(!visible);
    }

    @FXML
    private void cotizar() {
        try {
            Tatuaje preview = construirTatuajeDesdeFormulario(obtenerClienteFormulario());
            int total = preview.calcularPrecio();
            mostrarCotizacion(preview.getPrecioBase(), total);
            setMensaje("Cotización calculada: " + dinero(total));
        } catch (ValidacionException ve) {
            mostrarErrorCampo(ve.campo, ve.getMessage(), ve.foco);
        } catch (IllegalArgumentException e) {
            mostrarErrorGeneral("Error al cotizar", e.getMessage());
        }
    }

    @FXML
    private void registrar() {
        try {
            Cliente cliente = obtenerClienteFormulario();
            Tatuaje tatuaje = construirTatuajeDesdeFormulario(cliente);

            boolean guardado;
            if (editado != null) {
                if (editado.esEstadoFinal()) {
                    throw new IllegalArgumentException("No se puede editar un tatuaje finalizado o cancelado.");
                }
                guardado = tatuajes.actualizar(tatuaje);
            } else {
                guardado = tatuajes.registrar(tatuaje);
            }
            if (!guardado) {
                throw new PersistenciaException("No se pudo guardar el tatuaje " + tatuaje.getIdTatuaje());
            }
            setMensaje("Tatuaje " + tatuaje.getIdTatuaje() + " guardado correctamente.");

            cargarClientesEnCombo();
            limpiar();
            refrescar();
        } catch (ValidacionException ve) {
            mostrarErrorCampo(ve.campo, ve.getMessage(), ve.foco);
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrarErrorGeneral("No se pudo guardar", e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        cargando = true;
        try {
            editado = null;
            btnRegistrar.setText("✓ Registrar");
            txtId.clear();
            txtId.setDisable(false);
            txtDescripcion.clear();
            txtZona.clear();
            txtEstimadas.setText("1");
            txtSesiones.setText("0");
            dpFecha.setValue(LocalDate.now());
            cmbEstado.getSelectionModel().selectFirst();
            cmbEstado.setDisable(false);
            cmbRealismo.getSelectionModel().selectFirst();
            cmbReferencia.getSelectionModel().selectFirst();
            cmbEstilo.getSelectionModel().selectFirst();
            cmbDificultad.getSelectionModel().selectFirst();
            chkOtraSesion.setSelected(false);
            chkColor.setSelected(false);
            chkPersonalizado.setSelected(false);
            chkAclarado.setSelected(false);
            txtTatuajeAnterior.clear();
            txtRecargoColor.setText("0");
            txtRecargoColor.setDisable(true);
            txtRecargoTamano.setText("0");
            txtRecargoEspecifico.setText("0");
            txtRecargoSesiones.setText("0");
            tipos.selectToggle(btnRealista);
            tamanos.selectToggle(btnPequeno);
        } finally {
            cargando = false;
        }
        actualizarTipo();
    }

    @FXML
    private void editar() {
        Tatuaje seleccionado = tablaTatuajes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarErrorCampo("Tabla de tatuajes", "Selecciona un tatuaje de la tabla y luego haz clic en Editar.", tablaTatuajes);
            return;
        }

        if (seleccionado.esEstadoFinal()) {
            mostrarErrorGeneral("No se puede editar", "El tatuaje está " + seleccionado.getNombreEstado() + ".");
            return;
        }

        cargando = true;
        try {
            editado = seleccionado;
            btnRegistrar.setText("✓ Guardar cambios");

            txtId.setText(seleccionado.getIdTatuaje());
            txtId.setDisable(true);
            txtDescripcion.setText(seleccionado.getDescripcion());
            txtZona.setText(seleccionado.getZonaCorporal());
            dpFecha.setValue(seleccionado.getFechaRegistro());
            txtEstimadas.setText(String.valueOf(seleccionado.getCantidadSesionesEstimadas()));
            txtSesiones.setText(String.valueOf(seleccionado.getCantidadSesionesRealizadas()));
            chkOtraSesion.setSelected(seleccionado.isNecesitaOtraSesion());
            cmbEstado.setValue(seleccionado.getNombreEstado());
            cmbEstado.setDisable(false);

            cmbCliente.setValue(seleccionado.getCliente());
            cargarCliente(seleccionado.getCliente());

            switch (seleccionado.getTamano()) {
                case "Mediano" -> tamanos.selectToggle(btnMediano);
                case "Grande" -> tamanos.selectToggle(btnGrande);
                default -> tamanos.selectToggle(btnPequeno);
            }

            chkColor.setSelected(seleccionado.isConColor());
            txtRecargoColor.setText(String.valueOf(seleccionado.getRecargoColor()));
            txtRecargoColor.setDisable(!seleccionado.isConColor());
            txtRecargoTamano.setText(String.valueOf(seleccionado.getRecargoTamano()));
            txtRecargoSesiones.setText(String.valueOf(seleccionado.getRecargoSesionesAdicionales()));

            if (seleccionado instanceof TatuajeCaricatura caricatura) {
                tipos.selectToggle(btnCaricatura);
                cmbEstilo.setValue(caricatura.getEstiloCaricatura());
                chkPersonalizado.setSelected(caricatura.isDisenoPersonalizado());
            } else if (seleccionado instanceof TatuajeCoverUp coverUp) {
                tipos.selectToggle(btnCoverUp);
                txtTatuajeAnterior.setText(coverUp.getTatuajePorCubrir());
                chkAclarado.setSelected(coverUp.isRequiereAclaradoPrevio());
                cmbDificultad.setValue(coverUp.getNombreDificultadCobertura());
            } else if (seleccionado instanceof TatuajeRealista realista) {
                tipos.selectToggle(btnRealista);
                cmbRealismo.setValue(realista.getNombreNivelRealismo());
                cmbReferencia.setValue(realista.getTipoReferencia());
            }
            txtRecargoEspecifico.setText(String.valueOf(seleccionado.calcularRecargoEspecifico()));
        } finally {
            cargando = false;
        }

        actualizarTipo();
        txtSesiones.requestFocus();
        setMensaje("Editando tatuaje #" + seleccionado.getIdTatuaje() + ". Modifica los campos y haz clic en Guardar cambios.", "aviso-info");
    }

    @FXML
    private void eliminar() {
        Tatuaje seleccionado = tablaTatuajes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarErrorCampo("Tabla de tatuajes", "Selecciona un tatuaje para eliminar.", tablaTatuajes);
            return;
        }

        if (seleccionado.esEstadoFinal()) {
            mostrarErrorGeneral("No se puede eliminar", "El tatuaje está " + seleccionado.getNombreEstado() + ".");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar tatuaje");
        confirmacion.setHeaderText("¿Deseas eliminar " + seleccionado.getIdTatuaje() + "?");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            if (!tatuajes.eliminar(seleccionado.getIdTatuaje())) {
                throw new PersistenciaException("No se encontró el tatuaje para eliminar.");
            }
            if (editado != null && editado.getIdTatuaje().equals(seleccionado.getIdTatuaje())) {
                limpiar();
            }
            if (refrescar()) {
                setMensaje("Tatuaje " + seleccionado.getIdTatuaje() + " eliminado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarErrorGeneral("Error al eliminar", e.getMessage());
        }
    }

    private void invalidarCotizacion() {
        boolean esCaricatura = tipos.getSelectedToggle() == btnCaricatura;
        boolean esCoverUp = tipos.getSelectedToggle() == btnCoverUp;

        int precioBase = esCaricatura
                ? TatuajeCaricatura.PRECIO_BASE
                : (esCoverUp ? TatuajeCoverUp.PRECIO_BASE_COVER : TatuajeRealista.PRECIO_BASE);

        int recargoColor = chkColor.isSelected() ? parseEnteroSilencioso(txtRecargoColor) : 0;
        int recargoTamano = parseEnteroSilencioso(txtRecargoTamano);
        int recargoEspecifico = 0;
        if ((!esCaricatura && !esCoverUp) || (esCaricatura && chkPersonalizado.isSelected())
                || (esCoverUp && chkAclarado.isSelected())) {
            recargoEspecifico = parseEnteroSilencioso(txtRecargoEspecifico);
        }
        int recargoSesiones = parseEnteroSilencioso(txtRecargoSesiones);

        int recargosComunes = Tatuaje.calcularRecargosComunes(recargoTamano, recargoColor, recargoSesiones);
        int total = Tatuaje.calcularPrecio(precioBase, recargosComunes, recargoEspecifico);
        mostrarCotizacion(precioBase, total);
    }

    private void mostrarCotizacion(int precioBase, int total) {
        lblPrecioBase.setText(dinero(precioBase));
        lblRecargos.setText(dinero(total - precioBase));
        lblPrecioFinal.setText(dinero(total));
    }

    private int parseEnteroSilencioso(TextField campo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private Cliente obtenerClienteFormulario() {
        String rut = requerirTexto(txtRut, "RUT", "Falta ingresar el RUT del cliente.");
        String nombre = requerirTexto(txtNombre, "Nombre", "Falta ingresar el nombre del cliente.");
        String apellido = requerirTexto(txtApellido, "Apellido", "Falta ingresar el apellido del cliente.");
        String telefono = requerirTexto(txtTelefono, "Teléfono", "Falta ingresar el teléfono del cliente.");
        String correo = requerirTexto(txtCorreo, "Correo electrónico", "Falta ingresar el correo electrónico del cliente.");

        LocalDate fechaCli = (cmbCliente.getValue() != null && cmbCliente.getValue().getFechaRegistro() != null)
                ? cmbCliente.getValue().getFechaRegistro()
                : LocalDate.now();

        try {
            return new Cliente(rut, nombre, apellido, telefono, correo, fechaCli);
        } catch (IllegalArgumentException e) {
            throw new ValidacionException("Datos del cliente", e.getMessage(), txtRut);
        }
    }

    private Tatuaje construirTatuajeDesdeFormulario(Cliente cliente) {
        String id = requerirTexto(txtId, "ID tatuaje", "Falta ingresar el ID numérico del tatuaje (ejemplo: 101).");
        if (!id.matches("[0-9]+")) {
            throw new ValidacionException("ID tatuaje", "Solo se permiten números en el ID (ejemplo: 101).", txtId);
        }

        String descripcion = requerirTexto(txtDescripcion, "Descripción", "Falta ingresar la descripción del tatuaje.");
        String zona = requerirTexto(txtZona, "Zona corporal", "Falta ingresar la zona corporal.");

        LocalDate fecha = dpFecha.getValue();
        if (fecha == null) {
            throw new ValidacionException("Fecha de registro", "Falta seleccionar la fecha de registro.", dpFecha);
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new ValidacionException("Fecha de registro", "La fecha de registro no puede ser futura.", dpFecha);
        }

        int estimadas = parseEnteroCampo(txtEstimadas, "Sesiones estimadas", 1);
        int realizadas = parseEnteroCampo(txtSesiones, "Sesiones realizadas", 0);
        boolean necesitaOtra = chkOtraSesion.isSelected();
        int estado = mapearEstadoTexto(cmbEstado.getValue());

        String tamano = obtenerTamanoSeleccionado();
        int recargoTamano = parseEnteroCampo(txtRecargoTamano, "Recargo por tamaño", 0);
        boolean conColor = chkColor.isSelected();
        int recargoColor = conColor ? parseEnteroCampo(txtRecargoColor, "Recargo por color", 0) : 0;
        int recargoSesiones = parseEnteroCampo(txtRecargoSesiones, "Recargo por sesiones", 0);
        int recargoEspecifico = parseEnteroCampo(txtRecargoEspecifico, lblEspecifico.getText(), 0);

        Tatuaje tatuaje;
        try {
            if (tipos.getSelectedToggle() == btnCaricatura) {
                boolean personalizado = chkPersonalizado.isSelected();
                String estilo = cmbEstilo.getValue();
                if (estilo == null || estilo.isBlank()) {
                    throw new ValidacionException("Estilo de caricatura", "Selecciona un estilo de caricatura.", cmbEstilo);
                }
                tatuaje = new TatuajeCaricatura(
                        id, cliente, descripcion, zona, fecha, tamano, recargoTamano,
                        conColor, recargoColor, estimadas, realizadas, recargoSesiones,
                        necesitaOtra, personalizado, estilo, recargoEspecifico
                );
            } else if (tipos.getSelectedToggle() == btnCoverUp) {
                String anterior = requerirTexto(
                        txtTatuajeAnterior,
                        "Tatuaje por cubrir",
                        "Falta describir el tatuaje anterior que deseas cubrir."
                );
                boolean aclarar = chkAclarado.isSelected();
                int dificultad = mapearNivelTres(cmbDificultad.getValue());
                tatuaje = new TatuajeCoverUp(
                        id, cliente, descripcion, zona, fecha, tamano, recargoTamano,
                        conColor, recargoColor, estimadas, realizadas, recargoSesiones,
                        necesitaOtra, anterior, aclarar, recargoEspecifico, dificultad
                );
            } else {
                int nivel = mapearNivelTres(cmbRealismo.getValue());
                String referencia = cmbReferencia.getValue();
                if (referencia == null || referencia.isBlank()) {
                    throw new ValidacionException("Tipo de referencia", "Selecciona un tipo de referencia.", cmbReferencia);
                }
                tatuaje = new TatuajeRealista(
                        id, cliente, descripcion, zona, fecha, tamano, recargoTamano,
                        conColor, recargoColor, estimadas, realizadas, recargoSesiones,
                        necesitaOtra, nivel, referencia, recargoEspecifico
                );
            }

            tatuaje.setEstado(estado);
            return tatuaje;
        } catch (ValidacionException ve) {
            throw ve;
        } catch (IllegalArgumentException e) {
            throw new ValidacionException("Datos del tatuaje", e.getMessage(), txtId);
        }
    }

    private String requerirTexto(TextField campo, String nombreCampo, String mensajeFaltante) {
        String valor = campo.getText().trim();
        if (valor.isEmpty()) {
            throw new ValidacionException(nombreCampo, mensajeFaltante, campo);
        }
        return valor;
    }

    private int parseEnteroCampo(TextField campo, String nombreCampo, int minimoPermitido) {
        String texto = requerirTexto(campo, nombreCampo, "Falta ingresar un valor en " + nombreCampo + ".");
        int valor;
        try {
            valor = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new ValidacionException(nombreCampo, "El valor ingresado en " + nombreCampo + " no es un número entero válido.", campo);
        }
        if (valor < minimoPermitido) {
            throw new ValidacionException(nombreCampo, "En " + nombreCampo + " debes ingresar al menos " + minimoPermitido + ".", campo);
        }
        return valor;
    }

    private String obtenerTamanoSeleccionado() {
        if (tamanos.getSelectedToggle() == btnMediano) return "Mediano";
        if (tamanos.getSelectedToggle() == btnGrande) return "Grande";
        return "Pequeño";
    }

    private int mapearEstadoTexto(String estado) {
        if (estado == null) return Tatuaje.COTIZADO;
        return switch (estado) {
            case "Agendado" -> Tatuaje.AGENDADO;
            case "En proceso" -> Tatuaje.EN_PROCESO;
            case "Finalizado" -> Tatuaje.FINALIZADO;
            case "Cancelado" -> Tatuaje.CANCELADO;
            default -> Tatuaje.COTIZADO;
        };
    }

    private int mapearNivelTres(String valor) {
        if (valor == null) return 1;
        return switch (valor) {
            case "Medio", "Media" -> 2;
            case "Alto", "Alta" -> 3;
            default -> 1;
        };
    }

    private void mostrarErrorCampo(String campo, String detalle, Control foco) {
        foco.requestFocus();
        mostrarErrorGeneral("Revisa el campo: " + campo, detalle);
    }

    private void mostrarErrorGeneral(String titulo, String detalle) {
        setMensaje(titulo + ": " + detalle, "aviso-error");
    }

    private boolean refrescar() {
        List<Tatuaje> todos;
        try {
            todos = tatuajes.obtenerTodos();
        } catch (PersistenciaException e) {
            mostrarErrorGeneral("Error al consultar tatuajes", e.getMessage());
            return false;
        }

        String filtro = txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        List<Tatuaje> filtrados = new ArrayList<>();
        long sumaTotal = 0;

        for (Tatuaje t : todos) {
            boolean coincide = filtro.isEmpty()
                    || t.getIdTatuaje().toLowerCase(Locale.ROOT).contains(filtro)
                    || t.getCliente().getRut().toLowerCase(Locale.ROOT).contains(filtro)
                    || t.getCliente().getNombreCompleto().toLowerCase(Locale.ROOT).contains(filtro);
            if (coincide) {
                filtrados.add(t);
                sumaTotal += t.calcularPrecio();
            }
        }

        datosTabla.setAll(filtrados);
        lblCantidad.setText(filtrados.size() + (filtrados.size() == 1 ? " registro" : " registros"));
        lblTotal.setText("Total: " + dinero(sumaTotal));
        return true;
    }

    private String dinero(long monto) {
        return formatoCLP.format(monto);
    }

    private void setMensaje(String texto) {
        setMensaje(texto, "aviso-exito");
    }

    private void setMensaje(String texto, String estilo) {
        lblMensaje.getStyleClass().removeAll("aviso-exito", "aviso-error", "aviso-info");
        lblMensaje.getStyleClass().add(estilo);
        lblMensaje.setText(texto);
    }
}
