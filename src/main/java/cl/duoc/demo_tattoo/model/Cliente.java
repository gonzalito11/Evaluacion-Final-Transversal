package cl.duoc.demo_tattoo.model;

import java.time.LocalDate;
import java.util.Objects;

public class Cliente {

    private final String rut;
    private String nombre;
    private String apellido;
    private String telefono;
    private String correo;
    private LocalDate fechaRegistro;

    public Cliente(String rut, String nombre, String apellido,
                   String telefono, String correo,
                   LocalDate fechaRegistro) {

        this.rut = normalizarRut(rut);

        setNombre(nombre);
        setApellido(apellido);
        setTelefono(telefono);
        setCorreo(correo);
        setFechaRegistro(fechaRegistro);
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = validarTexto(nombre,
                "Debe ingresar el nombre del cliente.");
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = validarTexto(apellido,
                "Debe ingresar el apellido del cliente.");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {

        if (telefono == null ||
                !telefono.matches("\\+?[0-9]{9,15}")) {

            throw new IllegalArgumentException(
                    "Debe ingresar un teléfono válido.");
        }

        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {

        if (correo == null ||
                !correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "Debe ingresar un correo electrónico válido.");
        }

        this.correo = correo;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {

        if (fechaRegistro == null ||
                fechaRegistro.isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La fecha de registro no es válida.");
        }

        this.fechaRegistro = fechaRegistro;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public static String normalizarRut(String rut) {

        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException(
                    "Debe ingresar el RUT del cliente.");
        }

        String rutLimpio = rut.trim()
                .replace(".", "")
                .toUpperCase();

        if (!rutLimpio.matches("[0-9]{7,8}-[0-9K]")) {

            throw new IllegalArgumentException(
                    "El RUT debe tener el formato 12345678-5.");
        }

        return rutLimpio;
    }

    private String validarTexto(String texto, String mensaje) {

        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }

        return texto.trim();
    }

    @Override
    public String toString() {
        return rut + " - " + getNombreCompleto();
    }

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof Cliente)) {
            return false;
        }

        Cliente cliente = (Cliente) objeto;

        return rut.equals(cliente.getRut());
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }
}