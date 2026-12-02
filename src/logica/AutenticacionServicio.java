package logica;

import dao.IUsuarioDAO;
import entidad.Usuario;
import java.sql.*;

public class AutenticacionServicio {
    private final IUsuarioDAO usuarioDAO;
    private Usuario usuarioAutenticado;

    public AutenticacionServicio(IUsuarioDAO usuarioDAO) {

        if (usuarioDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de usuario es obligatorio."
            );
        }

        this.usuarioDAO = usuarioDAO;
        this.usuarioAutenticado = null;
    }

    public Usuario iniciarSesion(String username, String password) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }

        Usuario usuario = usuarioDAO.consultarPorUsername(username.trim());

        if (usuario == null || !usuario.isActivo()) {
            return null;
        }

        boolean passwordCorrecto = SeguridadPassword.verificarPassword(
                password,
                usuario.getPasswordHash()
        );

        if (!passwordCorrecto) {
            return null;
        }

        usuarioAutenticado = usuario;

        return usuarioAutenticado;
    }

    public void cerrarSesion() {
        usuarioAutenticado = null;
    }
}
