package cl.duoc.demo_tattoo.dao;

import cl.duoc.demo_tattoo.model.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDao {
    List<Cliente> listarTodos() throws SQLException;
    boolean insertar(Cliente cliente) throws SQLException;
}

