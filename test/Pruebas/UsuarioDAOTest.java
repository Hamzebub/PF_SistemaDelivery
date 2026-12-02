/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Pruebas;

import conexion.Conexion;
import dao.UsuarioDAO;
import entidad.Cliente;
import entidad.Rol;
import entidad.Usuario;
import static org.junit.Assert.*;
import org.junit.Test;
import java.sql.*;
import logica.SeguridadPassword;
/**
 *
 * @author Migue
 */
public class UsuarioDAOTest {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Test
    public void probarConsultaAdministrador() throws SQLException {

        String username = "admin_test_" + System.currentTimeMillis();

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPasswordHash(
                SeguridadPassword.generarHash("Admin123")
        );
        usuario.setRol(Rol.ADMINISTRADOR);
        usuario.setCliente(null);
        usuario.setActivo(true);

        int idUsuario = registrarUsuarioDirectamente(usuario);

        try {
            Usuario resultado =
                    usuarioDAO.consultarPorUsername(username);

            assertNotNull(resultado);
            assertEquals(username, resultado.getUsername());
            assertEquals(Rol.ADMINISTRADOR, resultado.getRol());
            assertNull(resultado.getCliente());

        } finally {
            eliminarUsuario(idUsuario);
        }
    }

    @Test
    public void probarConsultaCliente() throws SQLException {

        String username = "cliente_test_" + System.currentTimeMillis();

        int idCliente = registrarCliente();

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPasswordHash(
                SeguridadPassword.generarHash("Cliente123")
        );
        usuario.setRol(Rol.CLIENTE);

        Cliente cliente = new Cliente();
        cliente.setIdCliente(idCliente);

        usuario.setCliente(cliente);
        usuario.setActivo(true);

        int idUsuario = registrarUsuarioDirectamente(usuario);

        try {
            Usuario resultado =
                    usuarioDAO.consultarPorUsername(username);

            assertNotNull(resultado);
            assertEquals(Rol.CLIENTE, resultado.getRol());
            assertNotNull(resultado.getCliente());
            assertEquals(idCliente,
                    resultado.getCliente().getIdCliente());
            assertEquals("Cliente Test",
                    resultado.getCliente().getNombreCompleto());

        } finally {
            eliminarUsuario(idUsuario);
            eliminarCliente(idCliente);
        }
    }

    private int registrarCliente() throws SQLException {

        String sql = """
            INSERT INTO Cliente
                (Nombres, Apellidos, Telefono, Direccion)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(
                     sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, "Cliente");
            ps.setString(2, "Test");
            ps.setString(3, "999999999");
            ps.setString(4, "Direccion de prueba");

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo registrar el cliente de prueba.");
    }

    private int registrarUsuarioDirectamente(Usuario usuario)
            throws SQLException {

        String sql = """
            INSERT INTO Usuario
                (Username, PasswordHash, Rol, IdCliente, Activo)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(
                     sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getPasswordHash());
            ps.setString(3, usuario.getRol().name());

            if (usuario.getCliente() == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, usuario.getCliente().getIdCliente());
            }

            ps.setBoolean(5, usuario.isActivo());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo registrar el usuario de prueba.");
    }

    private void eliminarUsuario(int idUsuario) throws SQLException {

        String sql = "DELETE FROM Usuario WHERE IdUsuario = ?";

        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }

    private void eliminarCliente(int idCliente) throws SQLException {

        String sql = "DELETE FROM Cliente WHERE IdCliente = ?";

        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            ps.executeUpdate();
        }
    }
}
