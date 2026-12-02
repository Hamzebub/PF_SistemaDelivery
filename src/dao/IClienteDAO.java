package dao;

import entidad.Cliente;
import java.util.List;
import java.sql.*;

public interface IClienteDAO {
    boolean registrar(Cliente cliente) throws SQLException;

    Cliente consultarPorId(int idCliente) throws SQLException;

    List<Cliente> listar() throws SQLException;

    List<Cliente> buscarPorNombre(String nombre) throws SQLException;

    boolean actualizar(Cliente cliente) throws SQLException;

    boolean eliminar(int idCliente) throws SQLException;
}
