package cl.duoc.demo_tattoo.dao;

import cl.duoc.demo_tattoo.model.Tatuaje;


import java.util.List;

public interface TatuajeDao {

    List<Tatuaje> listarTodos() throws PersistenciaException;

    boolean insertar(Tatuaje tatuaje) throws PersistenciaException;

    boolean actualizar(Tatuaje tatuaje) throws PersistenciaException;

    boolean actualizarEstado(String idTatuaje, int nuevoEstado) throws PersistenciaException;

    boolean eliminar(String idTatuaje) throws PersistenciaException;
}