package dao;

import conexion.Conexion;
import entidad.Cliente;
import entidad.Rol;
import entidad.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class UsuarioDAO implements IUsuarioDAO{

    private static final String SELECT_USUARIOS = """
        SELECT
            u.IdUsuario,
            u.Username,
            u.PasswordHash,
            u.Rol,
            u.IdCliente,
            u.Activo,
            c.Nombres,
            c.Apellidos,
            c.Telefono,
            c.Direccion
        FROM Usuario u
        LEFT JOIN Cliente c ON u.IdCliente = c.IdCliente
    """;

    @Override
    public boolean registrar(Usuario usuario) {

        String sql = """
            INSERT INTO Usuario (
                Username, PasswordHash, Rol, IdCliente, Activo
            )
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection cn = Conexion.obtenerConexion()) {

            if (cn == null) {
                throw new SQLException("No se pudo establecer la conexión.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setString(1, usuario.getUsername().trim());
                ps.setString(2, usuario.getPasswordHash());
                ps.setString(3, usuario.getRol().name());

                if (usuario.getCliente() != null) {
                    ps.setInt(4, usuario.getCliente().getIdCliente());
                } else {
                    ps.setNull(4, Types.INTEGER);
                }

                ps.setBoolean(5, usuario.isActivo());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar el usuario.", e);
        }
    }

    @Override
    public Usuario consultarPorId(int idUsuario) {

        String sql = SELECT_USUARIOS + " WHERE u.IdUsuario = ?";

        try (Connection cn = Conexion.obtenerConexion()) {

            if (cn == null) {
                throw new SQLException("No se pudo establecer la conexión.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setInt(1, idUsuario);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearUsuario(rs);
                    }
                }
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new RuntimeException("Error al consultar el usuario.", e);
        }

        return null;
    }

    @Override
    public Usuario consultarPorUsername(String username) {

        String sql = SELECT_USUARIOS + " WHERE u.Username = ?";

        try (Connection cn = Conexion.obtenerConexion()) {

            if (cn == null) {
                throw new SQLException("No se pudo establecer la conexión.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setString(1, username);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearUsuario(rs);
                    }
                }
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new RuntimeException(
                    "Error al consultar el usuario por username.", e
            );
        }

        return null;
    }

    @Override
    public List<Usuario> listar() {

        List<Usuario> usuarios = new ArrayList<>();

        String sql = SELECT_USUARIOS + " ORDER BY u.IdUsuario";

        try (Connection cn = Conexion.obtenerConexion()) {

            if (cn == null) {
                throw new SQLException("No se pudo establecer la conexión.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    usuarios.add(mapearUsuario(rs));
                }
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new RuntimeException("Error al listar los usuarios.", e);
        }

        return usuarios;
    }

    @Override
    public boolean actualizar(Usuario usuario) {

        String sql = """
            UPDATE Usuario
            SET Username = ?,
                Rol = ?,
                IdCliente = ?,
                Activo = ?
            WHERE IdUsuario = ?
        """;

        try (Connection cn = Conexion.obtenerConexion()) {

            if (cn == null) {
                throw new SQLException("No se pudo establecer la conexión.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setString(1, usuario.getUsername().trim());
                ps.setString(2, usuario.getRol().name());

                if (usuario.getCliente() != null) {
                    ps.setInt(3, usuario.getCliente().getIdCliente());
                } else {
                    ps.setNull(3, Types.INTEGER);
                }

                ps.setBoolean(4, usuario.isActivo());
                ps.setInt(5, usuario.getIdUsuario());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el usuario.", e);
        }
    }

    @Override
    public boolean actualizarPassword(int idUsuario, String passwordHash) {

        String sql = """
            UPDATE Usuario
            SET PasswordHash = ?
            WHERE IdUsuario = ?
        """;

        try (Connection cn = Conexion.obtenerConexion()) {

            if (cn == null) {
                throw new SQLException("No se pudo establecer la conexión.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setString(1, passwordHash);
                ps.setInt(2, idUsuario);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al actualizar la contraseña.", e
            );
        }
    }

    @Override
    public boolean eliminar(int idUsuario) {

        String sql = """
            UPDATE Usuario
            SET Activo = 0
            WHERE IdUsuario = ?
        """;

        try (Connection cn = Conexion.obtenerConexion()) {

            if (cn == null) {
                throw new SQLException("No se pudo establecer la conexión.");
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {

                ps.setInt(1, idUsuario);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al desactivar el usuario.", e);
        }
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {

        Usuario usuario = new Usuario();

        usuario.setIdUsuario(rs.getInt("IdUsuario"));
        usuario.setUsername(rs.getString("Username"));
        usuario.setPasswordHash(rs.getString("PasswordHash"));
        usuario.setRol(Rol.valueOf(rs.getString("Rol")));
        usuario.setActivo(rs.getBoolean("Activo"));

        int idCliente = rs.getInt("IdCliente");

        if (!rs.wasNull()) {

            Cliente cliente = new Cliente(
                    idCliente,
                    rs.getString("Nombres"),
                    rs.getString("Apellidos"),
                    rs.getString("Telefono"),
                    rs.getString("Direccion")
            );

            usuario.setCliente(cliente);
        }

        return usuario;
    }
    
}
