package cl.duoc.demo_tattoo.model;
import java.time.LocalDate;
import java.util.Objects;

public abstract class Tatuaje {

    public static final int VALOR_SESION_ADICIONAL = 10000;
    public static final int RECARGO_COLOR = 20000;

    public static final int COTIZADO = 0;
    public static final int EN_PROCESO = 1;
    public static final int FINALIZADO = 2;
    public static final int CANCELADO = 3;

    private final String idTatuaje;
    private String descripcion;
    private String zonaCorporal;
    private LocalDate fechaRegistro;
    private int cantidadDeSesiones;
    private boolean conColor;
    private boolean necesitaOtraSesion;
    private int precioProximaSesion;
    private int estado;

    protected Tatuaje(String idTatuaje,
                      String descripcion,
                      String zonaCorporal,
                      LocalDate fechaRegistro,
                      int cantidadDeSesiones,
                      boolean conColor,
                      boolean necesitaOtraSesion,
                      int precioProximaSesion) {
        this.idTatuaje = validarTextoNoVacio(idTatuaje, "El ID del tatuaje no puede estar vacío.");
        setDescripcion(descripcion);
        setZonaCorporal(zonaCorporal);
        setFechaRegistro(fechaRegistro);
        setCantidadDeSesiones(cantidadDeSesiones);
        this.conColor = conColor;
        setNecesitaOtraSesion(necesitaOtraSesion);
        setPrecioProximaSesion(precioProximaSesion);
        this.estado = COTIZADO;
    }

    public String getIdTatuaje() {
        return idTatuaje;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = validarTextoNoVacio(descripcion, "La descripción no puede estar vacía.");
    }

    public String getZonaCorporal() {
        return zonaCorporal;
    }

    public void setZonaCorporal(String zonaCorporal) {
        this.zonaCorporal = validarTextoNoVacio(zonaCorporal, "La zona corporal no puede estar vacía.");
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        if (fechaRegistro == null) {
            throw new IllegalArgumentException("La fecha de registro no puede ser nula.");
        }
        this.fechaRegistro = fechaRegistro;
    }

    public int getCantidadDeSesiones() {
        return cantidadDeSesiones;
    }

    public void setCantidadDeSesiones(int cantidadDeSesiones) {
        if (cantidadDeSesiones <= 0) {
            throw new IllegalArgumentException("La cantidad de sesiones debe ser mayor que 0.");
        }
        this.cantidadDeSesiones = cantidadDeSesiones;
    }

    public boolean isConColor() {
        return conColor;
    }

    public void setConColor(boolean conColor) {
        this.conColor = conColor;
    }

    public boolean isNecesitaOtraSesion() {
        return necesitaOtraSesion;
    }

    public void setNecesitaOtraSesion(boolean necesitaOtraSesion) {
        this.necesitaOtraSesion = necesitaOtraSesion;
        if (!necesitaOtraSesion) {
            this.precioProximaSesion = 0;
        }
    }

    public int getPrecioProximaSesion() {
        return precioProximaSesion;
    }

    public void setPrecioProximaSesion(int precioProximaSesion) {
        if (precioProximaSesion < 0) {
            throw new IllegalArgumentException("El precio de la próxima sesión no puede ser negativo.");
        }
        this.precioProximaSesion = necesitaOtraSesion ? precioProximaSesion : 0;
    }

    public String getTextoProximaSesion() {
        if (!necesitaOtraSesion) {
            return "No requiere";
        }
        return "Sí ($" + precioProximaSesion + ")";
    }

    public int getEstado() {
        return estado;
    }

    public boolean esEstadoFinal() {
        return this.estado == FINALIZADO || this.estado == CANCELADO;
    }

    public void setEstado(int nuevoEstado) {
        if (nuevoEstado != COTIZADO &&
                nuevoEstado != EN_PROCESO &&
                nuevoEstado != FINALIZADO &&
                nuevoEstado != CANCELADO) {
            throw new IllegalArgumentException("Estado de tatuaje no válido: " + nuevoEstado);
        }
        if (esEstadoFinal() && this.estado != nuevoEstado) {
            throw new IllegalStateException("El tatuaje ya está en un estado final y no puede modificarse.");
        }
        this.estado = nuevoEstado;
    }

    protected int calcularRecargoSesionesAdicionales() {
        int sesionesAdicionales = Math.max(0, getCantidadDeSesiones() - 1);
        return sesionesAdicionales * VALOR_SESION_ADICIONAL;
    }

    public String getNombreEstado() {
        return switch (this.estado) {
            case COTIZADO -> "COTIZADO";
            case EN_PROCESO -> "EN_PROCESO";
            case FINALIZADO -> "FINALIZADO";
            case CANCELADO -> "CANCELADO";
            default -> "DESCONOCIDO";
        };
    }

    protected int calcularRecargoColor() {
        return conColor ? RECARGO_COLOR : 0;
    }

    public abstract int calcularPrecio();

    private String validarTextoNoVacio(String valor, String mensajeError) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        return valor.trim();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                "idTatuaje='" + idTatuaje + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", zonaCorporal='" + zonaCorporal + '\'' +
                ", fechaRegistro=" + fechaRegistro +
                ", cantidadDeSesiones=" + cantidadDeSesiones +
                ", conColor=" + conColor +
                ", necesitaOtraSesion=" + necesitaOtraSesion +
                ", precioProximaSesion=" + precioProximaSesion +
                ", estado=" + estado +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tatuaje otro)) {
            return false;
        }
        return Objects.equals(idTatuaje, otro.idTatuaje);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTatuaje);
    }
}