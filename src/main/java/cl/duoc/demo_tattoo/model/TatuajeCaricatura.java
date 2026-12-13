package cl.duoc.demo_tattoo.model;

import java.time.LocalDate;

public class TatuajeCaricatura extends Tatuaje {

    public static final int PRECIO_BASE = 30000;
    public static final int INCREMENTO_DETALLE = 10000;

    private int nivelDetalle;

    public TatuajeCaricatura(String idTatuaje,
                             String descripcion,
                             String zonaCorporal,
                             LocalDate fechaRegistro,
                             int cantidadDeSesiones,
                             boolean conColor,
                             boolean necesitaOtraSesion,
                             int precioProximaSesion,
                             int nivelDetalle) {
        super(idTatuaje, descripcion, zonaCorporal, fechaRegistro, cantidadDeSesiones,
                conColor, necesitaOtraSesion, precioProximaSesion);
        setNivelDetalle(nivelDetalle);
    }

    public int getNivelDetalle() {
        return nivelDetalle;
    }

    public void setNivelDetalle(int nivelDetalle) {
        if (nivelDetalle < 1 || nivelDetalle > 3) {
            throw new IllegalArgumentException("El nivel de detalle debe estar entre 1 y 3.");
        }
        this.nivelDetalle = nivelDetalle;
    }

    @Override
    public int calcularPrecio() {
        int precioBaseConDetalle = PRECIO_BASE + ((nivelDetalle - 1) * INCREMENTO_DETALLE);
        return precioBaseConDetalle + calcularRecargoColor() + calcularRecargoSesionesAdicionales();
    }

    @Override
    public String toString() {
        return super.toString() + " -> TatuajeCaricatura{" +
                "nivelDetalle=" + nivelDetalle +
                ", precio=" + calcularPrecio() +
                '}';
    }
}