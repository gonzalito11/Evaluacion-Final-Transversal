package cl.duoc.demo_tattoo.model;

import java.time.LocalDate;

public class TatuajeRealista extends Tatuaje {

    public static final int TARIFA_HORA_BASE = 45000;

    public TatuajeRealista(String idTatuaje,
                           String descripcion,
                           String zonaCorporal,
                           LocalDate fechaRegistro,
                           int cantidadDeSesiones,
                           boolean conColor,
                           boolean necesitaOtraSesion,
                           int precioProximaSesion) {
        super(idTatuaje, descripcion, zonaCorporal, fechaRegistro, cantidadDeSesiones,
                conColor, necesitaOtraSesion, precioProximaSesion);
    }

    @Override
    public int calcularPrecio() {
        return TARIFA_HORA_BASE + calcularRecargoColor() + calcularRecargoSesionesAdicionales();
    }

    @Override
    public String toString() {
        return super.toString() + " -> TatuajeRealista{" +
                "precio=" + calcularPrecio() +
                '}';
    }
}