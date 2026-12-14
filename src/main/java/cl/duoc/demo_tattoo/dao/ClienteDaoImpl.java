package cl.duoc.demo_tattoo.dao;

import cl.duoc.demo_tattoo.conexion.ConexionBD;
import cl.duoc.demo_tattoo.model.Cliente;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClienteDaoImpl implements ClienteDao {

    private static final String SQL_SELECT_ALL = """
            SELECT rut_cliente, nombre, apellido, nombre_completo, telefono, correo, fecha_registro
            FROM cliente
            ORDER BY nombre_completo ASC
            """;

    private static final String SQL_UPSERT_CLIENTE = """
            INSERT INTO cliente (rut_cliente, nombre, apellido, nombre_completo, telefono, correo, fecha_registro)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                nombre = VALUES(nombre),
                apellido = VALUES(apellido),
                nombre_completo = VALUES(nombre_completo),
                telefono = VALUES(telefono),
                correo = VALUES(correo)
            """;

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SQL_SELECT_ALL);
            rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar clientes.", e);
        } finally {
            ConexionBD.cerrar(rs, ps, conn);
        }
    }

    @Override
    public boolean insertar(Cliente cliente) throws PersistenciaException {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SQL_UPSERT_CLIENTE);
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getApellido());
            ps.setString(4, cliente.getNombreCompleto());
            ps.setString(5, cliente.getTelefono());
            ps.setString(6, cliente.getCorreo());
            ps.setDate(7, Date.valueOf(cliente.getFechaRegistro()));

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el cliente.", e);
        } finally {
            ConexionBD.cerrar(ps, conn);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        String rut = rs.getString("rut_cliente");
        String nombre = rs.getString("nombre");
        String apellido = rs.getString("apellido");
        String telefono = rs.getString("telefono");
        String correo = rs.getString("correo");
        Date fechaSql = rs.getDate("fecha_registro");
        LocalDate fechaRegistro = fechaSql != null ? fechaSql.toLocalDate() : LocalDate.now();

        if ((nombre == null || nombre.isBlank()) || (apellido == null || apellido.isBlank())) {
            String completo = rs.getString("nombre_completo");
            String[] partes = separarNombre(completo);
            nombre = partes[0];
            apellido = partes[1];
        }

        return new Cliente(rut, nombre, apellido, telefono, correo, fechaRegistro);
    }

    private String[] separarNombre(String completo) {
        if (completo == null || completo.isBlank()) {
            return new String[]{"SinNombre", "SinApellido"};
        }
        String limpio = completo.trim().replaceAll("\\s+", " ");
        int espacio = limpio.indexOf(' ');
        if (espacio <= 0) {
            return new String[]{limpio, "SinApellido"};
        }
        return new String[]{
                limpio.substring(0, espacio).trim(),
                limpio.substring(espacio + 1).trim()
        };
    }
}