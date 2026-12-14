package cl.duoc.demo_tattoo.model;
import java.time.LocalDate;
import java.util.Objects;

public abstract class Tatuaje implements Cotizable {
    public static final int COTIZADO = 0;
    public static final int AGENDADO = 1;
    public static final int EN_PROCESO = 2;
    public static final int FINALIZADO = 3;
    public static final int CANCELADO = 4;
    private final String idTatuaje;
    private Cliente cliente;
    private String descripcion;
    private String zonaCorporal;
    private LocalDate fechaRegistro;
    private String tamano;
    private int recargoTamano;
    private boolean conColor;
    private int recargoColor;
    private int cantidadSesionesEstimadas;
    private int cantidadSesionesRealizadas;
    private int recargoSesionesAdicionales;
    private boolean necesitaOtraSesion;
    private int estado;

    protected Tatuaje(String idTatuaje, Cliente cliente,
                      String descripcion, String zonaCorporal,
                      LocalDate fechaRegistro, String tamano,
                      int recargoTamano, boolean conColor,
                      int recargoColor,
                      int cantidadSesionesEstimadas,
                      int cantidadSesionesRealizadas,
                      int recargoSesionesAdicionales,
                      boolean necesitaOtraSesion) {
        if (idTatuaje == null || !idTatuaje.trim().matches("[0-9]+")) {
            throw new IllegalArgumentException(
                    "El ID del tatuaje debe contener solo números (ejemplo: 101).");
        }
        this.idTatuaje = idTatuaje.trim();
        setCliente(cliente);
        setDescripcion(descripcion);
        setZonaCorporal(zonaCorporal);
        setFechaRegistro(fechaRegistro);
        setTamano(tamano);
        setRecargoTamano(recargoTamano);
        setConColor(conColor);
        setRecargoColor(recargoColor);
        setCantidadSesionesEstimadas(cantidadSesionesEstimadas);
        setCantidadSesionesRealizadas(cantidadSesionesRealizadas);
        setRecargoSesionesAdicionales(recargoSesionesAdicionales);
        setNecesitaOtraSesion(necesitaOtraSesion);
        this.estado = COTIZADO;
    }

    public String getIdTatuaje() {
        return idTatuaje;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Debe asociar un cliente al tatuaje.");
        }

        this.cliente = cliente;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = validarTextoNoVacio(
                descripcion, "Debe ingresar una descripción.");
    }

    public String getZonaCorporal() {
        return zonaCorporal;
    }

    public void setZonaCorporal(String zonaCorporal) {
        this.zonaCorporal = validarTextoNoVacio(
                zonaCorporal, "Debe ingresar la zona corporal.");
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        if (fechaRegistro == null ||
                fechaRegistro.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La fecha de registro no puede ser futura ni estar vacía.");
        }
        this.fechaRegistro = fechaRegistro;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (!"Pequeño".equals(tamano) &&
                !"Mediano".equals(tamano) &&
                !"Grande".equals(tamano)) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un tamaño válido.");
        }
        this.tamano = tamano;
    }

    public int getRecargoTamano() {
        return recargoTamano;
    }

    public void setRecargoTamano(int recargoTamano) {
        this.recargoTamano = validarMonto(
                recargoTamano, "El recargo por tamaño no puede ser negativo.");
    }

    public boolean isConColor() {
        return conColor;
    }

    public void setConColor(boolean conColor) {
        this.conColor = conColor;
        if (!conColor) {
            this.recargoColor = 0;
        }
    }

    public int getRecargoColor() {
        return recargoColor;
    }

    public void setRecargoColor(int recargoColor) {

        validarMonto(recargoColor,
                "El recargo por color no puede ser negativo.");
        if (conColor) {
            this.recargoColor = recargoColor;
        } else {
            this.recargoColor = 0;
        }
    }

    public int getCantidadSesionesEstimadas() {
        return cantidadSesionesEstimadas;
    }

    public void setCantidadSesionesEstimadas(
            int cantidadSesionesEstimadas) {
        if (cantidadSesionesEstimadas < 1) {
            throw new IllegalArgumentException(
                    "Las sesiones estimadas deben ser al menos 1.");
        }
        this.cantidadSesionesEstimadas = cantidadSesionesEstimadas;
    }

    public int getCantidadSesionesRealizadas() {
        return cantidadSesionesRealizadas;
    }

    public void setCantidadSesionesRealizadas(
            int cantidadSesionesRealizadas) {
        this.cantidadSesionesRealizadas = validarMonto(cantidadSesionesRealizadas,
                "Las sesiones realizadas no pueden ser negativas.");
    }

    public int getRecargoSesionesAdicionales() {
        return recargoSesionesAdicionales;
    }

    public void setRecargoSesionesAdicionales(
            int recargoSesionesAdicionales) {
        this.recargoSesionesAdicionales = validarMonto(
                recargoSesionesAdicionales,
                "El recargo por sesiones no puede ser negativo.");
    }

    public boolean isNecesitaOtraSesion() {
        return necesitaOtraSesion;
    }

    public void setNecesitaOtraSesion(boolean necesitaOtraSesion) {
        this.necesitaOtraSesion = necesitaOtraSesion;
    }

    public String getTextoProximaSesion() {
        if (necesitaOtraSesion) {
            return "Sí";
        }
        return "No";
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        if (estado < COTIZADO || estado > CANCELADO) {
            throw new IllegalArgumentException(
                    "El estado seleccionado no es válido.");
        }
        if (esEstadoFinal() && this.estado != estado) {
            throw new IllegalArgumentException(
                    "No se puede cambiar un estado terminal.");
        }
        this.estado = estado;
    }

    public boolean esEstadoFinal() {
        return estado == FINALIZADO || estado == CANCELADO;
    }

    public String getNombreEstado() {
        switch (estado) {
            case COTIZADO:
                return "Cotizado";
            case AGENDADO:
                return "Agendado";
            case EN_PROCESO:
                return "En proceso";
            case FINALIZADO:
                return "Finalizado";
            case CANCELADO:
                return "Cancelado";
            default:
                return "Desconocido";
        }
    }

    public int calcularRecargosComunes() {
        return calcularRecargosComunes(recargoTamano, recargoColor, recargoSesionesAdicionales);
    }

    public abstract int getPrecioBase();
    public abstract String getTipoTatuaje();
    public abstract int calcularRecargoEspecifico();

    @Override
    public int calcularPrecio() {
        return calcularPrecio(getPrecioBase(), calcularRecargosComunes(), calcularRecargoEspecifico());
    }

    public static int calcularRecargosComunes(int tamano, int color, int sesiones) {
        return tamano + color + sesiones;
    }

    public static int calcularPrecio(int base, int recargosComunes, int recargoEspecifico) {
        return base + recargosComunes + recargoEspecifico;
    }

    protected String validarTextoNoVacio(
            String texto, String mensaje) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
        return texto.trim();
    }

    protected int validarMonto(int monto, String mensaje) {
        if (monto < 0) {
            throw new IllegalArgumentException(mensaje);
        }
        return monto;
    }

    @Override
    public String toString() {

        return idTatuaje + " - "
                + getTipoTatuaje() + " - "
                + cliente.getNombreCompleto();
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Tatuaje)) {
            return false;
        }
        Tatuaje tatuaje = (Tatuaje) objeto;
        return idTatuaje.equals(tatuaje.getIdTatuaje());
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTatuaje);
    }
}