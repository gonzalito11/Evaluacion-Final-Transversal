package cl.duoc.demo_tattoo.dao;

import cl.duoc.demo_tattoo.model.Cliente;

import java.util.List;

public interface ClienteDao {
    List<Cliente> listarTodos() throws PersistenciaException;
    boolean insertar(Cliente cliente) throws PersistenciaException;
}

