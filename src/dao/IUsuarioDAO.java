package dao;

import entidad.Usuario;
import java.util.List;

public interface IUsuarioDAO {

    boolean registrar(Usuario usuario);

    Usuario consultarPorId(int idUsuario);

    Usuario consultarPorUsername(String username);

    List<Usuario> listar();

    boolean actualizar(Usuario usuario);

    boolean actualizarPassword(int idUsuario, String passwordHash);

    boolean eliminar(int idUsuario);
}
