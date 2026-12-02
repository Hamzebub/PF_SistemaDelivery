package Pruebas;

import conexion.Conexion;
import dao.UsuarioDAO;
import entidad.Rol;
import entidad.Usuario;
import org.junit.Test;
import java.sql.*;
import logica.*;
import static org.junit.Assert.*;

public class AutenticacionIntegracionTest {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Test
    public void iniciarSesionConBaseDeDatos() throws SQLException {

        String username = "login_test_" + System.currentTimeMillis();
        String password = "Admin123";

        int idUsuario = registrarUsuario(username, password);

        try {
            AutenticacionServicio servicio =
                    new AutenticacionServicio(usuarioDAO);

            // Credenciales correctas
            Usuario resultado =
                    servicio.iniciarSesion(username, password);

            assertNotNull(resultado);
            assertEquals(username, resultado.getUsername());
            assertEquals(Rol.ADMINISTRADOR, resultado.getRol());

            // Contraseña incorrecta
            servicio.cerrarSesion();

            Usuario resultadoIncorrecto =
                    servicio.iniciarSesion(username, "Incorrecta123");

            assertNull(resultadoIncorrecto);

        } finally {
            eliminarUsuario(idUsuario);
        }
    }

    @Test
    public void rechazarUsuarioInactivoEnBaseDeDatos()
            throws SQLException {

        String username = "login_inactivo_" + System.currentTimeMillis();

        int idUsuario = registrarUsuario(username, "Admin123");

        try {
            desactivarUsuario(idUsuario);

            AutenticacionServicio servicio =
                    new AutenticacionServicio(usuarioDAO);

            Usuario resultado =
                    servicio.iniciarSesion(username, "Admin123");

            assertNull(resultado);

        } finally {
            eliminarUsuario(idUsuario);
        }
    }

    private int registrarUsuario(String username, String password)
            throws SQLException {

        String sql = """
            INSERT INTO Usuario
                (Username, PasswordHash, Rol, IdCliente, Activo)
            VALUES (?, ?, 'ADMINISTRADOR', NULL, 1)
        """;

        String hash = SeguridadPassword.generarHash(password);

        try (Connection cn = Conexion.obtenerConexion()) {

            if (cn == null) {
                throw new SQLException("No hay conexión con SQL Server.");
            }

            try (PreparedStatement ps = cn.prepareStatement(
                    sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, username);
                ps.setString(2, hash);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }

        throw new SQLException("No se pudo registrar el usuario de prueba.");
    }

    private void desactivarUsuario(int idUsuario) throws SQLException {

        String sql = """
            UPDATE Usuario
            SET Activo = 0
            WHERE IdUsuario = ?
        """;

        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }

    private void eliminarUsuario(int idUsuario) throws SQLException {

        String sql = """
            DELETE FROM Usuario
            WHERE IdUsuario = ?
        """;

        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }
}
