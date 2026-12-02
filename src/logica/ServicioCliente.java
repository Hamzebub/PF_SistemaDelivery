package logica;

import dao.IClienteDAO;
import entidad.Cliente;
import java.sql.*;
import java.util.List;
public class ServicioCliente {

    private final IClienteDAO clienteDAO;

    public ServicioCliente(IClienteDAO clienteDAO) {

        if (clienteDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de cliente es obligatorio."
            );
        }

        this.clienteDAO = clienteDAO;
    }

    public boolean registrar(Cliente cliente) throws SQLException {

        validarCliente(cliente);

        return clienteDAO.registrar(cliente);
    }

    public Cliente consultarPorId(int idCliente) throws SQLException {

        validarId(idCliente);

        return clienteDAO.consultarPorId(idCliente);
    }

    public List<Cliente> listar() throws SQLException {

        return clienteDAO.listar();
    }

    public List<Cliente> buscarPorNombre(String nombre)
            throws SQLException {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe ingresar un nombre para buscar."
            );
        }

        return clienteDAO.buscarPorNombre(nombre.trim());
    }

    public boolean actualizar(Cliente cliente) throws SQLException {

        validarCliente(cliente);
        validarId(cliente.getIdCliente());

        return clienteDAO.actualizar(cliente);
    }

    public boolean eliminar(int idCliente) throws SQLException {

        validarId(idCliente);

        return clienteDAO.eliminar(idCliente);
    }

    private void validarCliente(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente es obligatorio."
            );
        }

        validarTexto(cliente.getNombres(), 100, "Los nombres");
        validarTexto(cliente.getApellidos(), 100, "Los apellidos");
        validarTexto(cliente.getTelefono(), 20, "El teléfono");
        validarTexto(cliente.getDireccion(), 200, "La dirección");
    }

    private void validarTexto(String valor, int longitudMaxima,
            String campo) {

        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    campo + " son obligatorios."
            );
        }

        if (valor.length() > longitudMaxima) {
            throw new IllegalArgumentException(
                    campo + " no pueden superar los "
                    + longitudMaxima + " caracteres."
            );
        }
    }

    private void validarId(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser mayor que cero."
            );
        }
    }
}
