package Pruebas;

import dao.ClienteDAO;
import entidad.*;
import java.sql.*;
import java.util.List;
import static org.junit.Assert.*;
import org.junit.Test;

public class ClienteDAOTest {
    @Test
    public void probarCRUDCompletoCliente() throws SQLException {

        ClienteDAO clienteDAO = new ClienteDAO();

        String identificador = String.valueOf(System.currentTimeMillis());

        Cliente cliente = new Cliente(
                0,
                "Nombres_" + identificador,
                "Apellidos_Test",
                "999888777",
                "Direccion de prueba"
        );

        // 1. Registrar
        boolean registrado = clienteDAO.registrar(cliente);

        assertTrue(registrado);
        assertTrue(cliente.getIdCliente() > 0);

        int idCliente = cliente.getIdCliente();

        // 2. Consultar por ID
        Cliente consultado = clienteDAO.consultarPorId(idCliente);

        assertNotNull(consultado);
        assertEquals(cliente.getNombres(), consultado.getNombres());

        // 3. Listar
        List<Cliente> clientes = clienteDAO.listar();

        boolean encontrado = false;

        for (Cliente c : clientes) {
            if (c.getIdCliente() == idCliente) {
                encontrado = true;
                break;
            }
        }

        assertTrue(encontrado);

        // 4. Buscar por nombre
        List<Cliente> resultados =
                clienteDAO.buscarPorNombre(identificador);

        assertFalse(resultados.isEmpty());

        // 5. Actualizar
        consultado.setNombres("Nombre_Actualizado");
        consultado.setApellidos("Apellido_Actualizado");
        consultado.setTelefono("987654321");
        consultado.setDireccion("Nueva direccion");

        boolean actualizado = clienteDAO.actualizar(consultado);

        assertTrue(actualizado);

        Cliente actualizadoBD =
                clienteDAO.consultarPorId(idCliente);

        assertEquals("Nombre_Actualizado",
                actualizadoBD.getNombres());

        assertEquals("Apellido_Actualizado",
                actualizadoBD.getApellidos());

        // 6. Eliminar físicamente
        boolean eliminado = clienteDAO.eliminar(idCliente);

        assertTrue(eliminado);

        Cliente eliminadoBD =
                clienteDAO.consultarPorId(idCliente);

        assertNull(eliminadoBD);

        System.out.println("CRUD de Cliente probado correctamente.");
    }

    @Test
    public void probarValidacionClienteInvalido() {

        ClienteDAO clienteDAO = new ClienteDAO();

        Cliente cliente = new Cliente(
                0,
                "",
                "Apellidos",
                "999888777",
                "Direccion"
        );

        try {
            clienteDAO.registrar(cliente);
            fail("Debió rechazarse el cliente.");

        } catch (IllegalArgumentException e) {
            assertEquals(
                    "Los nombres son obligatorios.",
                    e.getMessage()
            );
        } catch (SQLException e) {
            fail("No debería ejecutarse una consulta SQL.");
        }
    }
}
