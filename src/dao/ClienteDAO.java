package dao;

import conexion.Conexion;
import entidad.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO implements IClienteDAO{
    @Override
    public boolean registrar(Cliente cliente) throws SQLException {

        validarCliente(cliente);

        String sql = "INSERT INTO Cliente "
                + "(Nombres, Apellidos, Telefono, Direccion) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection cn = obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getNombres());
            ps.setString(2, cliente.getApellidos());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getDireccion());

            int filas = ps.executeUpdate();

            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        cliente.setIdCliente(rs.getInt(1));
                    }
                }

                return true;
            }

            return false;
        }
    }

    @Override
    public Cliente consultarPorId(int idCliente) throws SQLException {

        String sql = "SELECT IdCliente, Nombres, Apellidos, "
                + "Telefono, Direccion "
                + "FROM Cliente WHERE IdCliente = ?";

        try (Connection cn = obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }
        }

        return null;
    }

    @Override
    public List<Cliente> listar() throws SQLException {

        List<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT IdCliente, Nombres, Apellidos, "
                + "Telefono, Direccion "
                + "FROM Cliente ORDER BY IdCliente";

        try (Connection cn = obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }
        }

        return clientes;
    }

    @Override
    public List<Cliente> buscarPorNombre(String nombre)
            throws SQLException {

        List<Cliente> clientes = new ArrayList<>();

        if (nombre == null || nombre.trim().isEmpty()) {
            return clientes;
        }

        String sql = "SELECT IdCliente, Nombres, Apellidos, "
                + "Telefono, Direccion "
                + "FROM Cliente "
                + "WHERE Nombres LIKE ? OR Apellidos LIKE ? "
                + "ORDER BY Nombres, Apellidos";

        try (Connection cn = obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            String criterio = "%" + nombre.trim() + "%";

            ps.setString(1, criterio);
            ps.setString(2, criterio);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clientes.add(mapearCliente(rs));
                }
            }
        }

        return clientes;
    }

    @Override
    public boolean actualizar(Cliente cliente) throws SQLException {

        validarCliente(cliente);

        if (cliente.getIdCliente() <= 0) {
            throw new IllegalArgumentException(
                    "El ID del cliente no es válido."
            );
        }

        String sql = "UPDATE Cliente SET "
                + "Nombres = ?, Apellidos = ?, "
                + "Telefono = ?, Direccion = ? "
                + "WHERE IdCliente = ?";

        try (Connection cn = obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombres());
            ps.setString(2, cliente.getApellidos());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getDireccion());
            ps.setInt(5, cliente.getIdCliente());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idCliente) throws SQLException {

        if (idCliente <= 0) {
            throw new IllegalArgumentException(
                    "El ID del cliente no es válido."
            );
        }

        String sql = "DELETE FROM Cliente WHERE IdCliente = ?";

        try (Connection cn = obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            return ps.executeUpdate() > 0;
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {

        Cliente cliente = new Cliente();

        cliente.setIdCliente(rs.getInt("IdCliente"));
        cliente.setNombres(rs.getString("Nombres"));
        cliente.setApellidos(rs.getString("Apellidos"));
        cliente.setTelefono(rs.getString("Telefono"));
        cliente.setDireccion(rs.getString("Direccion"));

        return cliente;
    }

    private void validarCliente(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente es obligatorio."
            );
        }

        if (cliente.getNombres() == null
                || cliente.getNombres().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Los nombres son obligatorios."
            );
        }

        if (cliente.getNombres().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Los nombres no pueden superar 100 caracteres."
            );
        }

        if (cliente.getApellidos() == null
                || cliente.getApellidos().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Los apellidos son obligatorios."
            );
        }

        if (cliente.getApellidos().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Los apellidos no pueden superar 100 caracteres."
            );
        }

        if (cliente.getTelefono() == null
                || cliente.getTelefono().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El teléfono es obligatorio."
            );
        }

        if (cliente.getTelefono().trim().length() > 20) {
            throw new IllegalArgumentException(
                    "El teléfono no puede superar 20 caracteres."
            );
        }

        if (cliente.getDireccion() == null
                || cliente.getDireccion().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La dirección es obligatoria."
            );
        }

        if (cliente.getDireccion().trim().length() > 200) {
            throw new IllegalArgumentException(
                    "La dirección no puede superar 200 caracteres."
            );
        }
    }

    private Connection obtenerConexion() throws SQLException {

        Connection cn = Conexion.obtenerConexion();

        if (cn == null) {
            throw new SQLException(
                    "No se pudo establecer la conexión con SQL Server."
            );
        }

        return cn;
    }
}
