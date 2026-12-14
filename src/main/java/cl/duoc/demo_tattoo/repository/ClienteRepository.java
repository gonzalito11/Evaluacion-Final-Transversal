package cl.duoc.demo_tattoo.repository;

import cl.duoc.demo_tattoo.dao.ClienteDao;
import cl.duoc.demo_tattoo.dao.PersistenciaException;
import cl.duoc.demo_tattoo.model.Cliente;
import java.util.List;
import java.util.Objects;

public class ClienteRepository {
    private final ClienteDao clienteDao;

    public ClienteRepository(ClienteDao clienteDao) {
        this.clienteDao = Objects.requireNonNull(clienteDao, "El ClienteDao no puede ser nulo.");
    }

    public List<Cliente> obtenerTodos() throws PersistenciaException {
        return clienteDao.listarTodos();
    }

    public void registrar(Cliente cliente) throws PersistenciaException {
        Objects.requireNonNull(cliente, "El cliente no puede ser nulo.");
        if (!clienteDao.insertar(cliente)) {
            throw new PersistenciaException("No se insertó el cliente en la base de datos.");
        }
    }
}
