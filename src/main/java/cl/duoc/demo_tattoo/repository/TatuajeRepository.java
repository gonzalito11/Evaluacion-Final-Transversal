package cl.duoc.demo_tattoo.repository;

import cl.duoc.demo_tattoo.dao.TatuajeDao;
import cl.duoc.demo_tattoo.model.Tatuaje;

import java.sql.SQLException;
import java.util.List;

public class TatuajeRepository {

    private final TatuajeDao tatuajeDao;

    public TatuajeRepository(TatuajeDao tatuajeDao) {
        if (tatuajeDao == null) {
            throw new IllegalArgumentException("El DAO de tatuajes no puede ser nulo.");
        }
        this.tatuajeDao = tatuajeDao;
    }

    public List<Tatuaje> obtenerTodos() throws SQLException {
        return tatuajeDao.listarTodos();
    }

    public boolean registrar(Tatuaje tatuaje, int idCliente) throws SQLException {
        return tatuajeDao.insertar(tatuaje, idCliente);
    }

    public boolean actualizar(Tatuaje tatuaje, int idCliente) throws SQLException {
        return tatuajeDao.actualizar(tatuaje, idCliente);
    }

    public boolean cambiarEstado(Tatuaje tatuaje, int nuevoEstado) throws SQLException {
        if (tatuaje == null) {
            throw new IllegalArgumentException("El tatuaje no puede ser nulo.");
        }
        tatuaje.setEstado(nuevoEstado);
        return tatuajeDao.actualizarEstado(tatuaje.getIdTatuaje(), nuevoEstado);
    }

    public boolean eliminar(String idTatuaje) throws SQLException {
        return tatuajeDao.eliminar(idTatuaje);
    }
}