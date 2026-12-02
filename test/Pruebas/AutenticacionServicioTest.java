package Pruebas;

import dao.*;
import entidad.Cliente;
import entidad.Rol;
import entidad.Usuario;
import java.util.List;
import logica.AutenticacionServicio;
import logica.SeguridadPassword;
import static org.junit.Assert.*;
import org.junit.Test;

public class AutenticacionServicioTest {

    private Usuario crearUsuario(String username, String password,
            boolean activo) {

        Usuario usuario = new Usuario();

        usuario.setIdUsuario(1);
        usuario.setUsername(username);
        usuario.setPasswordHash(
                SeguridadPassword.generarHash(password)
        );
        usuario.setRol(Rol.ADMINISTRADOR);
        usuario.setCliente(null);
        usuario.setActivo(activo);

        return usuario;
    }

    private IUsuarioDAO crearDAO(Usuario usuarioEsperado) {

        return new IUsuarioDAO() {

            @Override
            public Usuario consultarPorUsername(String username) {

                if (usuarioEsperado != null
                        && usuarioEsperado.getUsername().equals(username)) {
                    return usuarioEsperado;
                }

                return null;
            }

            @Override
            public boolean registrar(Usuario usuario) {
                return false;
            }

            @Override
            public Usuario consultarPorId(int idUsuario) {
                return null;
            }

            @Override
            public List<Usuario> listar() {
                return null;
            }

            @Override
            public boolean actualizar(Usuario usuario) {
                return false;
            }

            @Override
            public boolean actualizarPassword(
                    int idUsuario, String passwordHash) {
                return false;
            }

            @Override
            public boolean eliminar(int idUsuario) {
                return false;
            }
        };
    }

    @Test
    public void iniciarSesionCorrectamente() {

        Usuario usuario = crearUsuario(
                "admin_test", "Admin123", true
        );

        AutenticacionServicio servicio =
                new AutenticacionServicio(crearDAO(usuario));

        Usuario resultado =
                servicio.iniciarSesion("admin_test", "Admin123");

        assertNotNull(resultado);
        assertEquals("admin_test", resultado.getUsername());
        assertEquals(Rol.ADMINISTRADOR, resultado.getRol());
    }

    @Test
    public void rechazarPasswordIncorrecto() {

        Usuario usuario = crearUsuario(
                "admin_test", "Admin123", true
        );

        AutenticacionServicio servicio =
                new AutenticacionServicio(crearDAO(usuario));

        Usuario resultado =
                servicio.iniciarSesion("admin_test", "Incorrecta123");

        assertNull(resultado);
    }

    @Test
    public void rechazarUsuarioInactivo() {

        Usuario usuario = crearUsuario(
                "admin_test", "Admin123", false
        );

        AutenticacionServicio servicio =
                new AutenticacionServicio(crearDAO(usuario));

        Usuario resultado =
                servicio.iniciarSesion("admin_test", "Admin123");

        assertNull(resultado);
    }

    @Test
    public void rechazarUsuarioInexistente() {

        AutenticacionServicio servicio =
                new AutenticacionServicio(crearDAO(null));

        Usuario resultado =
                servicio.iniciarSesion("desconocido", "Admin123");

        assertNull(resultado);
    }

    @Test
    public void rechazarCredencialesVacias() {

        Usuario usuario = crearUsuario(
                "admin_test", "Admin123", true
        );

        AutenticacionServicio servicio =
                new AutenticacionServicio(crearDAO(usuario));

        assertNull(servicio.iniciarSesion("", "Admin123"));
        assertNull(servicio.iniciarSesion("admin_test", ""));
        assertNull(servicio.iniciarSesion(null, "Admin123"));
        assertNull(servicio.iniciarSesion("admin_test", null));
    }

        
}
