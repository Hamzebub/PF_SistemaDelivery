package Pruebas;

import conexion.Conexion;
import dao.*;
import entidad.*;
import java.math.BigDecimal;
import logica.*;
import org.junit.Test;
import logica.patrones.state.EstadoPedidoFactory;
import java.sql.*;
import static org.junit.Assert.*;

public class PedidoIntegracionTest {
    
    private ServicioPedido crearServicio() {

        PedidoDAO pedidoDAO
                = new PedidoDAO(new EstadoPedidoFactory());

        EstadoPedidoDAO estadoDAO
                = new EstadoPedidoDAO();

        ModalidadEntregaDAO modalidadDAO
                = new ModalidadEntregaDAO();
        ClienteDAO _cliente = new ClienteDAO();
        ProductoDAO _producto = new ProductoDAO();

        return new ServicioPedido(
                pedidoDAO,
                estadoDAO,
                modalidadDAO,
                _cliente,
                _producto
        );
    }

    @Test
    public void probarFlujoCompletoPedido() throws SQLException {

        ServicioPedido servicio = crearServicio();

        // =========================================
        // 1. OBTENER EL ÚLTIMO ID ANTES DEL REGISTRO
        // =========================================
        int ultimoIdAntes = obtenerUltimoPedidoId();

        // =========================================
        // 2. CONSTRUIR EL CLIENTE
        // =========================================
        Cliente cliente = new Cliente();

        cliente.setIdCliente(1);

        // =========================================
        // 3. CONSTRUIR EL PRODUCTO
        // =========================================
        Producto producto = new Producto();

        producto.setIdProducto(1);
        producto.setNombre("Producto Prueba Integracion");
        producto.setPrecio(new BigDecimal("25.00"));
        producto.setActivo(true);

        // =========================================
        // 4. CONSTRUIR EL DETALLE
        // =========================================
        DetallePedido detalle = new DetallePedido();

        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecioUnitario(
                new BigDecimal("25.00")
        );

        // =========================================
        // 5. CONSTRUIR EL PEDIDO
        // =========================================
        ModalidadEntrega modalidad = new ModalidadEntrega();

        modalidad.setIdModalidad(1);

        Pedido pedido = new Pedido();

        pedido.setCliente(cliente);
        pedido.setModalidad(modalidad);

        pedido.agregarDetalle(detalle);

        // =========================================
        // 6. REGISTRAR EL PEDIDO
        // =========================================
        boolean registrado = servicio.registrarPedido(pedido);

        assertTrue(
                "El pedido debería registrarse correctamente",
                registrado
        );

        // Recuperar el ID generado por SQL Server.
        int idPedido = obtenerNuevoPedidoId(
                1,
                ultimoIdAntes
        );

        assertTrue(
                "SQL Server debería generar un ID para el pedido",
                idPedido > 0
        );

        // =========================================
        // 7. VERIFICAR EL REGISTRO EN LA BD
        // =========================================
        assertEquals(
                "El pedido debería iniciar en REGISTRADO",
                "REGISTRADO",
                consultarEstadoPedido(idPedido)
        );

        assertEquals(
                "El pedido debería tener un detalle",
                1,
                consultarCantidadDetalles(idPedido)
        );

        assertEquals(
                "El historial inicial debería tener un registro",
                1,
                consultarCantidadHistorial(idPedido)
        );

        // =========================================
        // 8. CONSULTAR EL PEDIDO DESDE EL SERVICIO
        // =========================================
        Pedido pedidoConsultado
                = servicio.consultarPedido(idPedido);

        assertNotNull(
                "El pedido debería recuperarse desde el DAO",
                pedidoConsultado
        );

        assertEquals(
                "El estado debería reconstruirse correctamente",
                "REGISTRADO",
                pedidoConsultado.getEstado().getCodigo()
        );

        assertEquals(
                "El pedido debería recuperar sus detalles",
                1,
                pedidoConsultado.getDetalles().size()
        );

        // =========================================
        // 9. CAMBIAR A CONFIRMADO
        // =========================================
        boolean actualizado = servicio.actualizarEstado(
                idPedido,
                AccionPedido.CONFIRMAR
        );

        assertTrue(
                "El cambio a CONFIRMADO debería realizarse",
                actualizado
        );

        assertEquals(
                "La base de datos debería reflejar CONFIRMADO",
                "CONFIRMADO",
                consultarEstadoPedido(idPedido)
        );

        assertEquals(
                "El historial debería registrar el cambio",
                2,
                consultarCantidadHistorial(idPedido)
        );

        // =========================================
        // 10. INTENTAR UNA TRANSICIÓN INVÁLIDA
        // =========================================
        int historialAntes = consultarCantidadHistorial(idPedido);

        assertThrows(
                IllegalStateException.class,
                () -> servicio.actualizarEstado(
                        idPedido,
                        AccionPedido.ENTREGAR
                )
        );

        // =========================================
        // 11. VERIFICAR QUE NO SE MODIFICÓ LA BD
        // =========================================
        assertEquals(
                "El estado debe permanecer CONFIRMADO",
                "CONFIRMADO",
                consultarEstadoPedido(idPedido)
        );

        assertEquals(
                "El historial no debe registrar una transición inválida",
                historialAntes,
                consultarCantidadHistorial(idPedido)
        );
    }

    @Test
    public void probarRegistroPedidoModalidadExpress() throws SQLException {

        ServicioPedido servicio = crearServicio();

        int ultimoIdAntes = obtenerUltimoPedidoId();

        Cliente cliente = new Cliente();
        cliente.setIdCliente(1);

        Producto producto = new Producto();
        producto.setIdProducto(1);
        producto.setNombre("Producto Prueba Integracion");
        producto.setPrecio(new BigDecimal("25.00"));
        producto.setActivo(true);

        DetallePedido detalle = new DetallePedido();
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecioUnitario(new BigDecimal("25.00"));

        ModalidadEntrega modalidad = new ModalidadEntrega();
        modalidad.setIdModalidad(2);

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setModalidad(modalidad);
        pedido.agregarDetalle(detalle);

        // Registrar pedido EXPRESS.
        boolean registrado = servicio.registrarPedido(pedido);

        assertTrue(
                "El pedido EXPRESS debería registrarse correctamente",
                registrado
        );

        // Recuperar ID generado por SQL Server.
        int idPedido = obtenerNuevoPedidoId(1, ultimoIdAntes);

        assertTrue(
                "SQL Server debería generar un ID para el pedido",
                idPedido > 0
        );

        // Consultar nuevamente desde el DAO.
        Pedido pedidoConsultado = servicio.consultarPedido(idPedido);

        assertNotNull(
                "El pedido debería recuperarse desde SQL Server",
                pedidoConsultado
        );

        // Verificar modalidad.
        assertEquals(
                2,
                pedidoConsultado.getModalidad().getIdModalidad()
        );

        // Verificar costo calculado por Strategy y recuperado de BD.
        assertEquals(
                0,
                new BigDecimal("10.00").compareTo(
                        pedidoConsultado.getCostoEntrega()
                )
        );

        // Verificar tiempo estimado recuperado de BD.
        assertEquals(
                25,
                pedidoConsultado.getTiempoEstimadoMinutos()
        );

        System.out.println("Pedido EXPRESS registrado y verificado.");
    }
    // =============================================
    // CONSULTAR EL ÚLTIMO ID REGISTRADO
    // =============================================

    private int obtenerUltimoPedidoId() throws SQLException {

        String sql
                = "SELECT ISNULL(MAX(IdPedido), 0) AS UltimoId "
                + "FROM Pedido";

        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("UltimoId");
            }
        }

        return 0;
    }

    // =============================================
    // OBTENER EL ID DEL PEDIDO RECIÉN REGISTRADO
    // =============================================
    private int obtenerNuevoPedidoId(
            int idCliente,
            int ultimoIdAntes
    ) throws SQLException {

        String sql
                = "SELECT TOP 1 IdPedido "
                + "FROM Pedido "
                + "WHERE IdCliente = ? "
                + "AND IdPedido > ? "
                + "ORDER BY IdPedido DESC";

        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            ps.setInt(2, ultimoIdAntes);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("IdPedido");
                }
            }
        }

        return 0;
    }

    // =============================================
    // CONSULTAR ESTADO ACTUAL DEL PEDIDO
    // =============================================
    private String consultarEstadoPedido(
            int idPedido
    ) throws SQLException {

        String sql
                = "SELECT e.Codigo "
                + "FROM Pedido p "
                + "INNER JOIN EstadoPedido e "
                + "ON p.IdEstado = e.IdEstado "
                + "WHERE p.IdPedido = ?";

        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("Codigo");
                }
            }
        }

        return null;
    }

    // =============================================
    // CONSULTAR CANTIDAD DE DETALLES
    // =============================================
    private int consultarCantidadDetalles(
            int idPedido
    ) throws SQLException {

        String sql
                = "SELECT COUNT(*) "
                + "FROM DetallePedido "
                + "WHERE IdPedido = ?";

        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // =============================================
    // CONSULTAR CANTIDAD DE REGISTROS DEL HISTORIAL
    // =============================================
    private int consultarCantidadHistorial(
            int idPedido
    ) throws SQLException {

        String sql
                = "SELECT COUNT(*) "
                + "FROM HistorialEstadoPedido "
                + "WHERE IdPedido = ?";

        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }
}
