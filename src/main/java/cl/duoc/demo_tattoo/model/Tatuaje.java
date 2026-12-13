package cl.duoc.demo_tattoo.model;
import java.time.LocalDate;

public abstract class Tatuaje {

    public static final int COTIZADO = 0;
    public static final int EN_PROCESO = 1;
    public static final int FINALIZADO = 2;
    public static final int CANCELADO = 3;

    private final String idTatuaje;
    private String descripcion;
    private String zonaCorporal;
    private LocalDate fechaRegistro;
    private int estado;

    protected Tatuaje(String idTatuaje,
                      String descripcion,
                      String zonaCorporal,
                      LocalDate fechaRegistro) {
        this.idTatuaje = validarTextoNoVacio(idTatuaje, "El ID del tatuaje no puede estar vacío.");
        setDescripcion(descripcion);
        setZonaCorporal(zonaCorporal);
        setFechaRegistro(fechaRegistro);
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
                ", estado=" + estado +
                '}';
    }
}