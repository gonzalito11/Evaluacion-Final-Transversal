package cl.duoc.demo_tattoo.model;

import java.time.LocalDate;

public class TatuajeCoverUp extends Tatuaje {

    public static final int PRECIO_BASE_COVER = 55000;

    private String tatuajePorCubrir;
    private boolean requiereAclaradoPrevio;
    private int precioAclaradoPrevio;
    private int nivelDificultadCobertura;

    public TatuajeCoverUp(
            String idTatuaje, Cliente cliente,
            String descripcion, String zonaCorporal,
            LocalDate fechaRegistro, String tamano,
            int recargoTamano, boolean conColor,
            int recargoColor,
            int cantidadSesionesEstimadas,
            int cantidadSesionesRealizadas,
            int recargoSesionesAdicionales,
            boolean necesitaOtraSesion,
            String tatuajePorCubrir,
            boolean requiereAclaradoPrevio,
            int precioAclaradoPrevio,
            int nivelDificultadCobertura) {

        super(idTatuaje, cliente, descripcion,
                zonaCorporal, fechaRegistro, tamano,
                recargoTamano, conColor, recargoColor,
                cantidadSesionesEstimadas,
                cantidadSesionesRealizadas,
                recargoSesionesAdicionales,
                necesitaOtraSesion);

        setTatuajePorCubrir(tatuajePorCubrir);
        setRequiereAclaradoPrevio(requiereAclaradoPrevio);
        setPrecioAclaradoPrevio(precioAclaradoPrevio);
        setNivelDificultadCobertura(nivelDificultadCobertura);
    }

    public String getTatuajePorCubrir() {
        return tatuajePorCubrir;
    }

    public void setTatuajePorCubrir(String tatuajePorCubrir) {

        this.tatuajePorCubrir = validarTextoNoVacio(
                tatuajePorCubrir,
                "Debe describir el tatuaje que se desea cubrir.");
    }

    public boolean isRequiereAclaradoPrevio() {
        return requiereAclaradoPrevio;
    }

    public void setRequiereAclaradoPrevio(
            boolean requiereAclaradoPrevio) {

        this.requiereAclaradoPrevio = requiereAclaradoPrevio;

        if (!requiereAclaradoPrevio) {
            this.precioAclaradoPrevio = 0;
        }
    }

    public int getPrecioAclaradoPrevio() {
        return precioAclaradoPrevio;
    }

    public void setPrecioAclaradoPrevio(int precioAclaradoPrevio) {

        validarMonto(precioAclaradoPrevio,
                "El recargo por aclarado no puede ser negativo.");

        if (requiereAclaradoPrevio) {
            this.precioAclaradoPrevio = precioAclaradoPrevio;
        } else {
            this.precioAclaradoPrevio = 0;
        }
    }

    public int getNivelDificultadCobertura() {
        return nivelDificultadCobertura;
    }

    public void setNivelDificultadCobertura(
            int nivelDificultadCobertura) {

        if (nivelDificultadCobertura < 1 ||
                nivelDificultadCobertura > 3) {

            throw new IllegalArgumentException(
                    "La dificultad debe estar entre 1 y 3.");
        }

        this.nivelDificultadCobertura = nivelDificultadCobertura;
    }

    public String getNombreDificultadCobertura() {

        switch (nivelDificultadCobertura) {

            case 1:
                return "Baja";

            case 2:
                return "Media";

            case 3:
                return "Alta";

            default:
                return "Desconocida";
        }
    }

    @Override
    public int getPrecioBase() {
        return PRECIO_BASE_COVER;
    }

    @Override
    public String getTipoTatuaje() {
        return "Cover-Up";
    }

    @Override
    public int calcularRecargoEspecifico() {

        if (requiereAclaradoPrevio) {
            return precioAclaradoPrevio;
        }

        return 0;
    }

    @Override
    public String getNombreRecargoEspecifico() {
        return "Aclarado previo";
    }

    @Override
    public int calcularPrecio() {

        return PRECIO_BASE_COVER
                + calcularRecargosComunes()
                + calcularRecargoEspecifico();
    }
}