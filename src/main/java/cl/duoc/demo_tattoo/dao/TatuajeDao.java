package cl.duoc.demo_tattoo.dao;

import cl.duoc.demo_tattoo.model.Tatuaje;

import java.sql.SQLException;
import java.util.List;

public interface TatuajeDao {

    List<Tatuaje> listarTodos() throws SQLException;

    boolean insertar(Tatuaje tatuaje, int idCliente) throws SQLException;

    boolean actualizar(Tatuaje tatuaje, int idCliente) throws SQLException;

    boolean actualizarEstado(String idTatuaje, int nuevoEstado) throws SQLException;

    boolean eliminar(String idTatuaje) throws SQLException;
}