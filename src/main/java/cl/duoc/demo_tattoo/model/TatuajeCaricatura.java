package cl.duoc.demo_tattoo.model;

import java.time.LocalDate;

public class TatuajeCaricatura extends Tatuaje {

    public static final int PRECIO_BASE = 30000;

    private boolean disenoPersonalizado;
    private String estiloCaricatura;
    private int recargoDisenoPersonalizado;

    public TatuajeCaricatura(
            String idTatuaje, Cliente cliente,
            String descripcion, String zonaCorporal,
            LocalDate fechaRegistro, String tamano,
            int recargoTamano, boolean conColor,
            int recargoColor,
            int cantidadSesionesEstimadas,
            int cantidadSesionesRealizadas,
            int recargoSesionesAdicionales,
            boolean necesitaOtraSesion,
            boolean disenoPersonalizado,
            String estiloCaricatura,
            int recargoDisenoPersonalizado) {

        super(idTatuaje, cliente, descripcion,
                zonaCorporal, fechaRegistro, tamano,
                recargoTamano, conColor, recargoColor,
                cantidadSesionesEstimadas,
                cantidadSesionesRealizadas,
                recargoSesionesAdicionales,
                necesitaOtraSesion);

        setDisenoPersonalizado(disenoPersonalizado);
        setEstiloCaricatura(estiloCaricatura);
        setRecargoDisenoPersonalizado(recargoDisenoPersonalizado);
    }

    public boolean isDisenoPersonalizado() {
        return disenoPersonalizado;
    }

    public void setDisenoPersonalizado(boolean disenoPersonalizado) {

        this.disenoPersonalizado = disenoPersonalizado;

        if (!disenoPersonalizado) {
            this.recargoDisenoPersonalizado = 0;
        }
    }

    public String getEstiloCaricatura() {
        return estiloCaricatura;
    }

    public void setEstiloCaricatura(String estiloCaricatura) {

        if (!"Anime".equals(estiloCaricatura) &&
                !"Cartoon".equals(estiloCaricatura) &&
                !"Cómic".equals(estiloCaricatura)) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un estilo de caricatura válido.");
        }

        this.estiloCaricatura = estiloCaricatura;
    }

    public int getRecargoDisenoPersonalizado() {
        return recargoDisenoPersonalizado;
    }

    public void setRecargoDisenoPersonalizado(
            int recargoDisenoPersonalizado) {

        validarMonto(recargoDisenoPersonalizado,
                "El recargo por diseño no puede ser negativo.");

        if (disenoPersonalizado) {
            this.recargoDisenoPersonalizado =
                    recargoDisenoPersonalizado;
        } else {
            this.recargoDisenoPersonalizado = 0;
        }
    }

    @Override
    public int getPrecioBase() {
        return PRECIO_BASE;
    }

    @Override
    public String getTipoTatuaje() {
        return "Caricatura";
    }

    @Override
    public int calcularRecargoEspecifico() {

        if (disenoPersonalizado) {
            return recargoDisenoPersonalizado;
        }

        return 0;
    }

    @Override
    public String getNombreRecargoEspecifico() {
        return "Diseño personalizado";
    }

    @Override
    public int calcularPrecio() {

        return PRECIO_BASE
                + calcularRecargosComunes()
                + calcularRecargoEspecifico();
    }
}