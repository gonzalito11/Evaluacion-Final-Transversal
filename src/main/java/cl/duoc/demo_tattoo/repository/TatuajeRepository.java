package cl.duoc.demo_tattoo.repository;

import cl.duoc.demo_tattoo.dao.TatuajeDao;
import cl.duoc.demo_tattoo.model.Tatuaje;

import cl.duoc.demo_tattoo.dao.PersistenciaException;
import java.util.List;

public class TatuajeRepository {

    private final TatuajeDao tatuajeDao;

    public TatuajeRepository(TatuajeDao tatuajeDao) {
        if (tatuajeDao == null) {
            throw new IllegalArgumentException("El DAO de tatuajes no puede ser nulo.");
        }
        this.tatuajeDao = tatuajeDao;
    }

    public List<Tatuaje> obtenerTodos() throws PersistenciaException {
        return tatuajeDao.listarTodos();
    }

    public boolean registrar(Tatuaje tatuaje) throws PersistenciaException {
        if (tatuaje.getEstado() != Tatuaje.COTIZADO) {
            throw new IllegalArgumentException("Un tatuaje nuevo debe comenzar en Cotizado.");
        }
        return tatuajeDao.insertar(tatuaje);
    }

    public boolean actualizar(Tatuaje tatuaje) throws PersistenciaException {
        return tatuajeDao.actualizar(tatuaje);
    }

    public boolean eliminar(String idTatuaje) throws PersistenciaException {
        return tatuajeDao.eliminar(idTatuaje);
    }
}