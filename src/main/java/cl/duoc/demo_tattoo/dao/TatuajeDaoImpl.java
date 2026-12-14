package cl.duoc.demo_tattoo.dao;

import cl.duoc.demo_tattoo.conexion.ConexionBD;
import cl.duoc.demo_tattoo.model.Cliente;
import cl.duoc.demo_tattoo.model.Tatuaje;
import cl.duoc.demo_tattoo.model.TatuajeCaricatura;
import cl.duoc.demo_tattoo.model.TatuajeCoverUp;
import cl.duoc.demo_tattoo.model.TatuajeRealista;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TatuajeDaoImpl implements TatuajeDao {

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

    private static final String SQL_INSERT_TATUAJE = """
            INSERT INTO tatuaje (
                id_tatuaje, rut_cliente, tipo_tatuaje, descripcion, zona_corporal,
                fecha_registro, tamano, recargo_tamano, con_color, recargo_color,
                sesiones_estimadas, sesiones_realizadas, recargo_sesiones,
                necesita_otra_sesion, estado
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_UPDATE_TATUAJE = """
            UPDATE tatuaje
            SET rut_cliente = ?, tipo_tatuaje = ?, descripcion = ?, zona_corporal = ?,
                fecha_registro = ?, tamano = ?, recargo_tamano = ?, con_color = ?,
                recargo_color = ?, sesiones_estimadas = ?, sesiones_realizadas = ?,
                recargo_sesiones = ?, necesita_otra_sesion = ?, estado = ?
            WHERE id_tatuaje = ?
            """;

    private static final String SQL_INSERT_REALISTA = """
            INSERT INTO tatuaje_realista (
                id_tatuaje, nivel_realismo, tipo_referencia, recargo_realismo
            ) VALUES (?, ?, ?, ?)
            """;

    private static final String SQL_UPDATE_REALISTA = """
            UPDATE tatuaje_realista
            SET nivel_realismo = ?, tipo_referencia = ?, recargo_realismo = ?
            WHERE id_tatuaje = ?
            """;

    private static final String SQL_INSERT_CARICATURA = """
            INSERT INTO tatuaje_caricatura (
                id_tatuaje, diseno_personalizado, estilo_caricatura, recargo_diseno
            ) VALUES (?, ?, ?, ?)
            """;

    private static final String SQL_UPDATE_CARICATURA = """
            UPDATE tatuaje_caricatura
            SET diseno_personalizado = ?, estilo_caricatura = ?, recargo_diseno = ?
            WHERE id_tatuaje = ?
            """;

    private static final String SQL_INSERT_COVER_UP = """
            INSERT INTO tatuaje_cover_up (
                id_tatuaje, tatuaje_por_cubrir, requiere_aclarado,
                precio_aclarado, dificultad_cobertura
            ) VALUES (?, ?, ?, ?, ?)
            """;

    private static final String SQL_UPDATE_COVER_UP = """
            UPDATE tatuaje_cover_up
            SET tatuaje_por_cubrir = ?, requiere_aclarado = ?,
                precio_aclarado = ?, dificultad_cobertura = ?
            WHERE id_tatuaje = ?
            """;

    private static final String SQL_DELETE_REALISTA = "DELETE FROM tatuaje_realista WHERE id_tatuaje = ?";
    private static final String SQL_DELETE_CARICATURA = "DELETE FROM tatuaje_caricatura WHERE id_tatuaje = ?";
    private static final String SQL_DELETE_COVER_UP = "DELETE FROM tatuaje_cover_up WHERE id_tatuaje = ?";

    private static final String SQL_SELECT_ALL = """
            SELECT t.id_tatuaje, t.rut_cliente, t.tipo_tatuaje, t.descripcion, t.zona_corporal,
                   t.fecha_registro, t.tamano, t.recargo_tamano, t.con_color,
                   t.recargo_color, t.sesiones_estimadas, t.sesiones_realizadas,
                   t.recargo_sesiones, t.necesita_otra_sesion, t.estado,
                   r.nivel_realismo, r.tipo_referencia, r.recargo_realismo,
                   c.diseno_personalizado, c.estilo_caricatura, c.recargo_diseno,
                   u.tatuaje_por_cubrir, u.requiere_aclarado,
                   u.precio_aclarado, u.dificultad_cobertura,
                   cl.nombre, cl.apellido,
                   cl.telefono, cl.correo, cl.fecha_registro AS cliente_fecha
            FROM tatuaje t
            INNER JOIN cliente cl ON t.rut_cliente = cl.rut_cliente
            LEFT JOIN tatuaje_realista r ON t.id_tatuaje = r.id_tatuaje
            LEFT JOIN tatuaje_caricatura c ON t.id_tatuaje = c.id_tatuaje
            LEFT JOIN tatuaje_cover_up u ON t.id_tatuaje = u.id_tatuaje
            ORDER BY t.fecha_registro DESC, CAST(t.id_tatuaje AS UNSIGNED) ASC
            """;

    private static final String SQL_UPDATE_ESTADO = """
            UPDATE tatuaje
            SET estado = ?
            WHERE id_tatuaje = ?
            """;

    private static final String SQL_DELETE_TATUAJE = """
            DELETE FROM tatuaje
            WHERE id_tatuaje = ?
            """;

    @Override
    public List<Tatuaje> listarTodos() throws PersistenciaException {
        List<Tatuaje> lista = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SQL_SELECT_ALL);
            rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(mapearTatuaje(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar tatuajes.", e);
        } finally {
            ConexionBD.cerrar(rs, ps, conn);
        }
    }

    @Override
    public boolean insertar(Tatuaje tatuaje) throws PersistenciaException {
        if (tatuaje == null || tatuaje.getCliente() == null) {
            throw new IllegalArgumentException("El tatuaje y su cliente son obligatorios.");
        }

        Connection conn = null;
        PreparedStatement psTatuaje = null;
        PreparedStatement psSubtipo = null;

        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            Cliente cliente = tatuaje.getCliente();
            guardarCliente(conn, cliente);

            psTatuaje = conn.prepareStatement(SQL_INSERT_TATUAJE);
            psTatuaje.setString(1, tatuaje.getIdTatuaje());
            psTatuaje.setString(2, cliente.getRut());
            psTatuaje.setString(3, resolverTipoSql(tatuaje));
            psTatuaje.setString(4, tatuaje.getDescripcion());
            psTatuaje.setString(5, tatuaje.getZonaCorporal());
            psTatuaje.setDate(6, Date.valueOf(tatuaje.getFechaRegistro()));
            psTatuaje.setString(7, tatuaje.getTamano());
            psTatuaje.setInt(8, tatuaje.getRecargoTamano());
            psTatuaje.setBoolean(9, tatuaje.isConColor());
            psTatuaje.setInt(10, tatuaje.getRecargoColor());
            psTatuaje.setInt(11, tatuaje.getCantidadSesionesEstimadas());
            psTatuaje.setInt(12, tatuaje.getCantidadSesionesRealizadas());
            psTatuaje.setInt(13, tatuaje.getRecargoSesionesAdicionales());
            psTatuaje.setBoolean(14, tatuaje.isNecesitaOtraSesion());
            psTatuaje.setInt(15, tatuaje.getEstado());

            if (psTatuaje.executeUpdate() <= 0) {
                conn.rollback();
                return false;
            }

            if (tatuaje instanceof TatuajeRealista realista) {
                psSubtipo = conn.prepareStatement(SQL_INSERT_REALISTA);
                psSubtipo.setString(1, realista.getIdTatuaje());
                psSubtipo.setInt(2, realista.getNivelRealismo());
                psSubtipo.setString(3, realista.getTipoReferencia());
                psSubtipo.setInt(4, realista.getRecargoRealismo());
            } else if (tatuaje instanceof TatuajeCaricatura caricatura) {
                psSubtipo = conn.prepareStatement(SQL_INSERT_CARICATURA);
                psSubtipo.setString(1, caricatura.getIdTatuaje());
                psSubtipo.setBoolean(2, caricatura.isDisenoPersonalizado());
                psSubtipo.setString(3, caricatura.getEstiloCaricatura());
                psSubtipo.setInt(4, caricatura.getRecargoDisenoPersonalizado());
            } else if (tatuaje instanceof TatuajeCoverUp coverUp) {
                psSubtipo = conn.prepareStatement(SQL_INSERT_COVER_UP);
                psSubtipo.setString(1, coverUp.getIdTatuaje());
                psSubtipo.setString(2, coverUp.getTatuajePorCubrir());
                psSubtipo.setBoolean(3, coverUp.isRequiereAclaradoPrevio());
                psSubtipo.setInt(4, coverUp.getPrecioAclaradoPrevio());
                psSubtipo.setInt(5, coverUp.getNivelDificultadCobertura());
            }

            if (psSubtipo != null && psSubtipo.executeUpdate() <= 0) {
                conn.rollback();
                return false;
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException(
                        "Ya existe un registro con un identificador duplicado. "
                                + "Verifica el ID del tatuaje " + tatuaje.getIdTatuaje() + ".", e);
            }
            throw new PersistenciaException(
                    "No se pudo registrar el tatuaje: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
            ConexionBD.cerrar(psSubtipo, psTatuaje, conn);
        }
    }

    @Override
    public boolean actualizar(Tatuaje tatuaje) throws PersistenciaException {
        if (tatuaje == null || tatuaje.getCliente() == null) {
            throw new IllegalArgumentException("El tatuaje y su cliente son obligatorios.");
        }

        Connection conn = null;
        PreparedStatement psTatuaje = null;
        PreparedStatement psSubtipo = null;

        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            Cliente cliente = tatuaje.getCliente();
            guardarCliente(conn, cliente);

            psTatuaje = conn.prepareStatement(SQL_UPDATE_TATUAJE);
            psTatuaje.setString(1, cliente.getRut());
            psTatuaje.setString(2, resolverTipoSql(tatuaje));
            psTatuaje.setString(3, tatuaje.getDescripcion());
            psTatuaje.setString(4, tatuaje.getZonaCorporal());
            psTatuaje.setDate(5, Date.valueOf(tatuaje.getFechaRegistro()));
            psTatuaje.setString(6, tatuaje.getTamano());
            psTatuaje.setInt(7, tatuaje.getRecargoTamano());
            psTatuaje.setBoolean(8, tatuaje.isConColor());
            psTatuaje.setInt(9, tatuaje.getRecargoColor());
            psTatuaje.setInt(10, tatuaje.getCantidadSesionesEstimadas());
            psTatuaje.setInt(11, tatuaje.getCantidadSesionesRealizadas());
            psTatuaje.setInt(12, tatuaje.getRecargoSesionesAdicionales());
            psTatuaje.setBoolean(13, tatuaje.isNecesitaOtraSesion());
            psTatuaje.setInt(14, tatuaje.getEstado());
            psTatuaje.setString(15, tatuaje.getIdTatuaje());

            if (psTatuaje.executeUpdate() <= 0) {
                conn.rollback();
                return false;
            }

            limpiarOtrasTablasSubtipo(conn, tatuaje);

            if (tatuaje instanceof TatuajeRealista realista) {
                psSubtipo = conn.prepareStatement(SQL_UPDATE_REALISTA);
                psSubtipo.setInt(1, realista.getNivelRealismo());
                psSubtipo.setString(2, realista.getTipoReferencia());
                psSubtipo.setInt(3, realista.getRecargoRealismo());
                psSubtipo.setString(4, realista.getIdTatuaje());
                if (psSubtipo.executeUpdate() <= 0) {
                    ConexionBD.cerrar(psSubtipo);
                    psSubtipo = conn.prepareStatement(SQL_INSERT_REALISTA);
                    psSubtipo.setString(1, realista.getIdTatuaje());
                    psSubtipo.setInt(2, realista.getNivelRealismo());
                    psSubtipo.setString(3, realista.getTipoReferencia());
                    psSubtipo.setInt(4, realista.getRecargoRealismo());
                    if (psSubtipo.executeUpdate() <= 0) {
                        conn.rollback();
                        return false;
                    }
                }
            } else if (tatuaje instanceof TatuajeCaricatura caricatura) {
                psSubtipo = conn.prepareStatement(SQL_UPDATE_CARICATURA);
                psSubtipo.setBoolean(1, caricatura.isDisenoPersonalizado());
                psSubtipo.setString(2, caricatura.getEstiloCaricatura());
                psSubtipo.setInt(3, caricatura.getRecargoDisenoPersonalizado());
                psSubtipo.setString(4, caricatura.getIdTatuaje());
                if (psSubtipo.executeUpdate() <= 0) {
                    ConexionBD.cerrar(psSubtipo);
                    psSubtipo = conn.prepareStatement(SQL_INSERT_CARICATURA);
                    psSubtipo.setString(1, caricatura.getIdTatuaje());
                    psSubtipo.setBoolean(2, caricatura.isDisenoPersonalizado());
                    psSubtipo.setString(3, caricatura.getEstiloCaricatura());
                    psSubtipo.setInt(4, caricatura.getRecargoDisenoPersonalizado());
                    if (psSubtipo.executeUpdate() <= 0) {
                        conn.rollback();
                        return false;
                    }
                }
            } else if (tatuaje instanceof TatuajeCoverUp coverUp) {
                psSubtipo = conn.prepareStatement(SQL_UPDATE_COVER_UP);
                psSubtipo.setString(1, coverUp.getTatuajePorCubrir());
                psSubtipo.setBoolean(2, coverUp.isRequiereAclaradoPrevio());
                psSubtipo.setInt(3, coverUp.getPrecioAclaradoPrevio());
                psSubtipo.setInt(4, coverUp.getNivelDificultadCobertura());
                psSubtipo.setString(5, coverUp.getIdTatuaje());
                if (psSubtipo.executeUpdate() <= 0) {
                    ConexionBD.cerrar(psSubtipo);
                    psSubtipo = conn.prepareStatement(SQL_INSERT_COVER_UP);
                    psSubtipo.setString(1, coverUp.getIdTatuaje());
                    psSubtipo.setString(2, coverUp.getTatuajePorCubrir());
                    psSubtipo.setBoolean(3, coverUp.isRequiereAclaradoPrevio());
                    psSubtipo.setInt(4, coverUp.getPrecioAclaradoPrevio());
                    psSubtipo.setInt(5, coverUp.getNivelDificultadCobertura());
                    if (psSubtipo.executeUpdate() <= 0) {
                        conn.rollback();
                        return false;
                    }
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw new PersistenciaException("No se pudo actualizar el tatuaje.", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
            ConexionBD.cerrar(psSubtipo, psTatuaje, conn);
        }
    }

    private void guardarCliente(Connection conn, Cliente cliente) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPSERT_CLIENTE)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getApellido());
            ps.setString(4, cliente.getNombreCompleto());
            ps.setString(5, cliente.getTelefono());
            ps.setString(6, cliente.getCorreo());
            ps.setDate(7, Date.valueOf(cliente.getFechaRegistro()));
            ps.executeUpdate();
        }
    }

    private void limpiarOtrasTablasSubtipo(Connection conn, Tatuaje tatuaje) throws SQLException {
        if (!(tatuaje instanceof TatuajeRealista)) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE_REALISTA)) {
                ps.setString(1, tatuaje.getIdTatuaje());
                ps.executeUpdate();
            }
        }
        if (!(tatuaje instanceof TatuajeCaricatura)) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE_CARICATURA)) {
                ps.setString(1, tatuaje.getIdTatuaje());
                ps.executeUpdate();
            }
        }
        if (!(tatuaje instanceof TatuajeCoverUp)) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE_COVER_UP)) {
                ps.setString(1, tatuaje.getIdTatuaje());
                ps.executeUpdate();
            }
        }
    }

    @Override
    public boolean actualizarEstado(String idTatuaje, int nuevoEstado) throws PersistenciaException {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SQL_UPDATE_ESTADO);
            ps.setInt(1, nuevoEstado);
            ps.setString(2, idTatuaje);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el estado.", e);
        } finally {
            ConexionBD.cerrar(ps, conn);
        }
    }

    @Override
    public boolean eliminar(String idTatuaje) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE_TATUAJE)) {
            conn.setAutoCommit(false);
            try {
                ps.setString(1, idTatuaje);
                boolean eliminado = ps.executeUpdate() > 0;
                conn.commit();
                return eliminado;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el tatuaje.", e);
        }
    }

    private String resolverTipoSql(Tatuaje tatuaje) {
        if (tatuaje instanceof TatuajeCaricatura) {
            return "CARICATURA";
        }
        if (tatuaje instanceof TatuajeCoverUp) {
            return "COVER_UP";
        }
        return "REALISTA";
    }

    private Tatuaje mapearTatuaje(ResultSet rs) throws SQLException {
        String rut = rs.getString("rut_cliente");
        String nombre = rs.getString("nombre");
        String apellido = rs.getString("apellido");
        String telefono = rs.getString("telefono");
        String correo = rs.getString("correo");
        Date fechaCliSql = rs.getDate("cliente_fecha");
        LocalDate fechaCli = fechaCliSql != null ? fechaCliSql.toLocalDate() : LocalDate.now();
        Cliente cliente = new Cliente(rut, nombre, apellido, telefono, correo, fechaCli);

        String id = rs.getString("id_tatuaje");
        String tipo = rs.getString("tipo_tatuaje");
        String descripcion = rs.getString("descripcion");
        String zona = rs.getString("zona_corporal");
        LocalDate fecha = rs.getDate("fecha_registro").toLocalDate();
        String tamano = rs.getString("tamano");
        int recargoTamano = rs.getInt("recargo_tamano");
        boolean conColor = rs.getBoolean("con_color");
        int recargoColor = rs.getInt("recargo_color");
        int sesionesEstimadas = Math.max(1, rs.getInt("sesiones_estimadas"));
        int sesionesRealizadas = Math.max(0, rs.getInt("sesiones_realizadas"));
        int recargoSesiones = rs.getInt("recargo_sesiones");
        boolean necesitaOtra = rs.getBoolean("necesita_otra_sesion");
        int estado = rs.getInt("estado");

        Tatuaje tatuaje;
        if ("CARICATURA".equalsIgnoreCase(tipo)) {
            boolean personalizado = rs.getBoolean("diseno_personalizado");
            String estilo = rs.getString("estilo_caricatura");
            int recargoDiseno = rs.getInt("recargo_diseno");
            tatuaje = new TatuajeCaricatura(
                    id, cliente, descripcion, zona, fecha, tamano, recargoTamano,
                    conColor, recargoColor, sesionesEstimadas, sesionesRealizadas,
                    recargoSesiones, necesitaOtra, personalizado, estilo, recargoDiseno
            );
        } else if ("COVER_UP".equalsIgnoreCase(tipo)) {
            String cubrir = rs.getString("tatuaje_por_cubrir");
            boolean aclarar = rs.getBoolean("requiere_aclarado");
            int precioAclarado = rs.getInt("precio_aclarado");
            int dificultad = Math.min(3, Math.max(1, rs.getInt("dificultad_cobertura")));
            tatuaje = new TatuajeCoverUp(
                    id, cliente, descripcion, zona, fecha, tamano, recargoTamano,
                    conColor, recargoColor, sesionesEstimadas, sesionesRealizadas,
                    recargoSesiones, necesitaOtra, cubrir, aclarar, precioAclarado, dificultad
            );
        } else {
            int nivelRealismo = Math.min(3, Math.max(1, rs.getInt("nivel_realismo")));
            String referencia = rs.getString("tipo_referencia");
            int recargoRealismo = rs.getInt("recargo_realismo");
            tatuaje = new TatuajeRealista(
                    id, cliente, descripcion, zona, fecha, tamano, recargoTamano,
                    conColor, recargoColor, sesionesEstimadas, sesionesRealizadas,
                    recargoSesiones, necesitaOtra, nivelRealismo, referencia, recargoRealismo
            );
        }

        tatuaje.setEstado(estado);
        return tatuaje;
    }
}