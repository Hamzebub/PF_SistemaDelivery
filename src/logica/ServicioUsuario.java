package logica;

import dao.IUsuarioDAO;
import entidad.Rol;
import entidad.Usuario;
import java.util.List;

public class ServicioUsuario {
     private final IUsuarioDAO usuarioDAO;

    public ServicioUsuario(IUsuarioDAO usuarioDAO) {

        if (usuarioDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de usuario es obligatorio."
            );
        }

        this.usuarioDAO = usuarioDAO;
    }

    public boolean registrar(Usuario usuario, String password) {

        validarUsuario(usuario);
        validarPassword(password);

        if (usuarioDAO.consultarPorUsername(
                usuario.getUsername().trim()) != null) {
            throw new IllegalArgumentException(
                    "El username ya se encuentra registrado."
            );
        }

        usuario.setUsername(usuario.getUsername().trim());
        usuario.setPasswordHash(
                SeguridadPassword.generarHash(password)
        );
        usuario.setActivo(true);

        return usuarioDAO.registrar(usuario);
    }

    public Usuario consultarPorId(int idUsuario) {

        validarId(idUsuario);

        return usuarioDAO.consultarPorId(idUsuario);
    }

    public Usuario consultarPorUsername(String username) {

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe ingresar un username."
            );
        }

        return usuarioDAO.consultarPorUsername(username.trim());
    }

    public List<Usuario> listar() {
        return usuarioDAO.listar();
    }

    public boolean actualizar(Usuario usuario) {

        validarUsuario(usuario);
        validarId(usuario.getIdUsuario());

        usuario.setUsername(usuario.getUsername().trim());

        Usuario existente = usuarioDAO.consultarPorUsername(
                usuario.getUsername()
        );

        if (existente != null
                && existente.getIdUsuario() != usuario.getIdUsuario()) {
            throw new IllegalArgumentException(
                    "El username ya pertenece a otro usuario."
            );
        }

        return usuarioDAO.actualizar(usuario);
    }

    public boolean cambiarPassword(
            int idUsuario, String nuevaPassword) {

        validarId(idUsuario);
        validarPassword(nuevaPassword);

        String passwordHash =
                SeguridadPassword.generarHash(nuevaPassword);

        return usuarioDAO.actualizarPassword(
                idUsuario, passwordHash
        );
    }

    public boolean eliminar(int idUsuario) {

        validarId(idUsuario);

        return usuarioDAO.eliminar(idUsuario);
    }

    private void validarUsuario(Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "El usuario es obligatorio."
            );
        }

        if (usuario.getUsername() == null
                || usuario.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El username es obligatorio."
            );
        }

        if (usuario.getUsername().trim().length() > 50) {
            throw new IllegalArgumentException(
                    "El username no puede superar los 50 caracteres."
            );
        }

        if (usuario.getRol() == null) {
            throw new IllegalArgumentException(
                    "Debe especificar el rol del usuario."
            );
        }

        if (usuario.getRol() == Rol.CLIENTE) {

            if (usuario.getCliente() == null
                    || usuario.getCliente().getIdCliente() <= 0) {
                throw new IllegalArgumentException(
                        "El usuario cliente debe estar vinculado "
                        + "a un cliente existente."
                );
            }

        } else if (usuario.getRol() == Rol.ADMINISTRADOR) {

            usuario.setCliente(null);
        }
    }

    private void validarPassword(String password) {

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres."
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
