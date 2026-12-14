package cl.duoc.demo_tattoo.model;

import java.time.LocalDate;

public class TatuajeRealista extends Tatuaje {

    public static final int PRECIO_BASE = 45000;

    private int nivelRealismo;
    private String tipoReferencia;
    private int recargoRealismo;

    public TatuajeRealista(
            String idTatuaje, Cliente cliente,
            String descripcion, String zonaCorporal,
            LocalDate fechaRegistro, String tamano,
            int recargoTamano, boolean conColor,
            int recargoColor,
            int cantidadSesionesEstimadas,
            int cantidadSesionesRealizadas,
            int recargoSesionesAdicionales,
            boolean necesitaOtraSesion,
            int nivelRealismo, String tipoReferencia,
            int recargoRealismo) {

        super(idTatuaje, cliente, descripcion,
                zonaCorporal, fechaRegistro, tamano,
                recargoTamano, conColor, recargoColor,
                cantidadSesionesEstimadas,
                cantidadSesionesRealizadas,
                recargoSesionesAdicionales,
                necesitaOtraSesion);

        setNivelRealismo(nivelRealismo);
        setTipoReferencia(tipoReferencia);
        setRecargoRealismo(recargoRealismo);
    }

    public int getNivelRealismo() {
        return nivelRealismo;
    }

    public void setNivelRealismo(int nivelRealismo) {

        if (nivelRealismo < 1 || nivelRealismo > 3) {
            throw new IllegalArgumentException(
                    "El nivel de realismo debe estar entre 1 y 3.");
        }

        this.nivelRealismo = nivelRealismo;
    }

    public String getNombreNivelRealismo() {

        switch (nivelRealismo) {

            case 1:
                return "Bajo";

            case 2:
                return "Medio";

            case 3:
                return "Alto";

            default:
                return "Desconocido";
        }
    }

    public String getTipoReferencia() {
        return tipoReferencia;
    }

    public void setTipoReferencia(String tipoReferencia) {

        if (!"Persona".equals(tipoReferencia) &&
                !"Animal".equals(tipoReferencia) &&
                !"Paisaje".equals(tipoReferencia) &&
                !"Objeto".equals(tipoReferencia)) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un tipo de referencia válido.");
        }

        this.tipoReferencia = tipoReferencia;
    }

    public int getRecargoRealismo() {
        return recargoRealismo;
    }

    public void setRecargoRealismo(int recargoRealismo) {

        this.recargoRealismo = validarMonto(
                recargoRealismo,
                "El recargo por realismo no puede ser negativo.");
    }

    @Override
    public int getPrecioBase() {
        return PRECIO_BASE;
    }

    @Override
    public String getTipoTatuaje() {
        return "Realista";
    }

    @Override
    public int calcularRecargoEspecifico() {
        return recargoRealismo;
    }

    @Override
    public String getNombreRecargoEspecifico() {
        return "Recargo por realismo";
    }

    @Override
    public int calcularPrecio() {

        return PRECIO_BASE
                + calcularRecargosComunes()
                + calcularRecargoEspecifico();
    }
}