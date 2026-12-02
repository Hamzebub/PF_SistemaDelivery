package Pruebas;


import dao.ProductoDAO;
import entidad.Producto;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.Assert.*;
import org.junit.Test;
import java.sql.*;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Migue
 */
public class ProductoDAOTest {

    @Test
    public void probarCRUDCompletoProducto() throws SQLException {

        ProductoDAO productoDAO = new ProductoDAO();

        // 1. Registrar producto
        String nombre = "ProductoTest_" + System.currentTimeMillis();

        Producto producto = new Producto(
                0,
                nombre,
                "Producto para pruebas de integración",
                new BigDecimal("15.50"),
                true
        );

        boolean registrado = productoDAO.registrar(producto);

        assertTrue("El producto debería registrarse.", registrado);
        assertTrue("Debe generarse un ID.", producto.getIdProducto() > 0);

        int idProducto = producto.getIdProducto();

        // 2. Consultar por ID
        Producto consultado = productoDAO.consultarPorId(idProducto);

        assertNotNull("El producto debería existir.", consultado);
        assertEquals(nombre, consultado.getNombre());
        assertEquals(0,
                new BigDecimal("15.50").compareTo(consultado.getPrecio()));

        // 3. Listar productos
        List<Producto> productos = productoDAO.listar();

        boolean encontrado = false;

        for (Producto p : productos) {
            if (p.getIdProducto() == idProducto) {
                encontrado = true;
                break;
            }
        }

        assertTrue("El producto debería aparecer en el listado.", encontrado);

        // 4. Buscar por nombre
        List<Producto> resultados
                = productoDAO.buscarPorNombre(nombre);

        assertFalse("La búsqueda debería encontrar el producto.",
                resultados.isEmpty());

        assertEquals(idProducto,
                resultados.get(0).getIdProducto());

        // 5. Actualizar producto
        consultado.setNombre(nombre + "_Actualizado");
        consultado.setDescripcion("Descripción actualizada");
        consultado.setPrecio(new BigDecimal("20.00"));

        boolean actualizado = productoDAO.actualizar(consultado);

        assertTrue("El producto debería actualizarse.", actualizado);

        Producto actualizadoBD
                = productoDAO.consultarPorId(idProducto);

        assertEquals(nombre + "_Actualizado",
                actualizadoBD.getNombre());

        assertEquals(0,
                new BigDecimal("20.00").compareTo(
                        actualizadoBD.getPrecio()));

        // 6. Baja lógica
        boolean eliminado = productoDAO.eliminar(idProducto);

        assertTrue("El producto debería darse de baja.", eliminado);

        Producto eliminadoBD
                = productoDAO.consultarPorId(idProducto);

        assertNotNull(eliminadoBD);
        assertFalse("El producto debería quedar inactivo.",
                eliminadoBD.isActivo());

        System.out.println("CRUD de Producto probado correctamente.");
    }

    @Test
    public void probarValidacionPrecioNegativo() {

        ProductoDAO productoDAO = new ProductoDAO();

        Producto producto = new Producto(
                0,
                "Producto inválido",
                "Prueba de validación",
                new BigDecimal("-10.00"),
                true
        );

        try {
            productoDAO.registrar(producto);
            fail("Debió rechazarse el precio negativo.");

        } catch (IllegalArgumentException e) {
            assertEquals(
                    "El precio del producto no es válido.",
                    e.getMessage()
            );
        } catch (SQLException e) {
            fail("No debería llegar a ejecutarse una consulta SQL.");
        }
    }
}
