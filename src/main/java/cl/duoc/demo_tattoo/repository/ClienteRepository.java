package cl.duoc.demo_tattoo.repository;

import cl.duoc.demo_tattoo.dao.ClienteDao;
import cl.duoc.demo_tattoo.model.Cliente;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class ClienteRepository {

    private final ClienteDao clienteDao;

    public ClienteRepository(ClienteDao clienteDao) {
        this.clienteDao = Objects.requireNonNull(clienteDao, "El ClienteDao no puede ser nulo.");
    }

    public List<Cliente> obtenerTodos() {
        try {
            return clienteDao.listarTodos();
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron cargar los clientes desde MySQL: " + e.getMessage(), e);
        }
    }

    public void registrar(Cliente cliente) {
        Objects.requireNonNull(cliente, "El cliente no puede ser nulo.");
        try {
            if (!clienteDao.insertar(cliente)) {
                throw new IllegalStateException("No se insertó el cliente en la base de datos.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al guardar el cliente en MySQL: " + e.getMessage(), e);
        }
    }
}