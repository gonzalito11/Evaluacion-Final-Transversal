package cl.duoc.demo_tattoo.model;

import java.time.LocalDate;

public class TatuajeCoverUp extends Tatuaje {

    public static final int PRECIO_BASE_COVER = 55000;

    private String tatuajePorCubrir;

    public TatuajeCoverUp(String idTatuaje,
                          String descripcion,
                          String zonaCorporal,
                          LocalDate fechaRegistro,
                          int cantidadDeSesiones,
                          boolean conColor,
                          boolean necesitaOtraSesion,
                          int precioProximaSesion,
                          String tatuajePorCubrir) {
        super(idTatuaje, descripcion, zonaCorporal, fechaRegistro, cantidadDeSesiones,
                conColor, necesitaOtraSesion, precioProximaSesion);
        setTatuajePorCubrir(tatuajePorCubrir);
    }

    public String getTatuajePorCubrir() {
        return tatuajePorCubrir;
    }

    public void setTatuajePorCubrir(String tatuajePorCubrir) {
        if (tatuajePorCubrir == null || tatuajePorCubrir.isBlank()) {
            throw new IllegalArgumentException("Debes indicar qué tatuaje se va a cubrir.");
        }
        this.tatuajePorCubrir = tatuajePorCubrir.trim();
    }

    @Override
    public int calcularPrecio() {
        return PRECIO_BASE_COVER + calcularRecargoColor() + calcularRecargoSesionesAdicionales();
    }

    @Override
    public String toString() {
        return super.toString() + " -> TatuajeCoverUp{" +
                "tatuajePorCubrir='" + tatuajePorCubrir + '\'' +
                ", precio=" + calcularPrecio() +
                '}';
    }
}