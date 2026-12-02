package Pruebas;
/*
import dao.*;
import dao.IPedidoDAO;
import entidad.*;
import entidad.Pedido;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import logica.ServicioPedido;
import logica.patrones.strategy.*;
import static org.junit.Assert.*;
import org.junit.Test;
*/
public class ServicioPedidoStrategyTest {
    /**
    @Test
    public void debeUtilizarLaEstrategiaAlRegistrarPedido() {

        // Modalidad recuperada desde la base de datos.
        ModalidadEntrega modalidad = new ModalidadEntrega();
        modalidad.setIdModalidad(1);
        modalidad.setCodigo("ESTANDAR");
        modalidad.setNombre("Entrega estándar");
        modalidad.setCosto(new BigDecimal("5.00"));
        modalidad.setTiempoEstimadoMinutos(60);
        modalidad.setActivo(true);

        // Cliente simulado.
        Cliente clienteBD = new Cliente();
        clienteBD.setIdCliente(1);

        // Producto simulado.
        Producto productoBD = new Producto();
        productoBD.setIdProducto(1);
        productoBD.setNombre("Producto de prueba");
        productoBD.setPrecio(new BigDecimal("25.00"));
        productoBD.setActivo(true);

        // Crear fábrica y reemplazar la estrategia estándar.
        ModalidadEntregaFactory factory =
                new ModalidadEntregaFactory();

        factory.registrarEstrategia(
            "ESTANDAR",
            new IModalidadEntrega() {

                @Override
                public BigDecimal calcularCosto(
                        ModalidadEntrega modalidad) {
                    return new BigDecimal("12.50");
                }

                @Override
                public int calcularTiempoEstimado(
                        ModalidadEntrega modalidad) {
                    return 35;
                }

                @Override
                public boolean validarCondicionesEntrega(
                        ModalidadEntrega modalidad) {
                    return modalidad != null && modalidad.isActivo();
                }
            }
        );

        // DAO simulados.
        FakePedidoDAO pedidoDAO = new FakePedidoDAO();
        FakeEstadoPedidoDAO estadoDAO = new FakeEstadoPedidoDAO();

        FakeModalidadEntregaDAO modalidadDAO =
                new FakeModalidadEntregaDAO(modalidad);

        IClienteDAO clienteDAO = crearDAO(
                IClienteDAO.class,
                Cliente.class,
                clienteBD
        );

        IProductoDAO productoDAO = crearDAO(
                IProductoDAO.class,
                Producto.class,
                productoBD
        );

        // Servicio con todas sus dependencias.
        ServicioPedido servicio = new ServicioPedido(
                pedidoDAO,
                estadoDAO,
                modalidadDAO,
                clienteDAO,
                productoDAO,
                factory
        );

        // Preparar cliente.
        Cliente cliente = new Cliente();
        cliente.setIdCliente(1);

        // Preparar producto.
        Producto producto = new Producto();
        producto.setIdProducto(1);

        // Preparar detalle.
        DetallePedido detalle = new DetallePedido();
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecioUnitario(new BigDecimal("25.00"));

        // Preparar pedido.
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setModalidad(modalidad);
        pedido.agregarDetalle(detalle);

        // Registrar pedido.
        boolean resultado = servicio.registrarPedido(pedido);

        // Verificar registro.
        assertTrue(resultado);
        assertNotNull(pedidoDAO.pedidoRegistrado);

        // Verificar costo calculado por Strategy.
        assertEquals(
                0,
                new BigDecimal("12.50").compareTo(
                        pedidoDAO.pedidoRegistrado.getCostoEntrega()
                )
        );

        // Verificar tiempo calculado por Strategy.
        assertEquals(
                35,
                pedidoDAO.pedidoRegistrado
                        .getTiempoEstimadoMinutos()
        );

        // Verificar subtotal del detalle.
        assertEquals(
                0,
                new BigDecimal("50.00").compareTo(
                        pedidoDAO.pedidoRegistrado
                                .getDetalles()
                                .get(0)
                                .getSubtotal()
                )
        );
    }
    */

    
    /*
    @SuppressWarnings("unchecked")
    private static <T> T crearDAO(
            Class<T> interfaz,
            Class<?> tipoEntidad,
            Object entidad) {

        return (T) Proxy.newProxyInstance(
                interfaz.getClassLoader(),
                new Class<?>[]{interfaz},
                (proxy, metodo, argumentos) -> {

                    if (metodo.getName().equals("consultarPorId")) {
                        return tipoEntidad.cast(entidad);
                    }

                    return null;
                }
        );
    }

    private static class FakePedidoDAO implements IPedidoDAO {

        private Pedido pedidoRegistrado;

        @Override
        public boolean registrar(Pedido pedido) {
            this.pedidoRegistrado = pedido;
            return true;
        }

        @Override
        public Pedido consultar(int id) {
            return null;
        }

        @Override
        public boolean actualizarEstado(
                int id,
                EstadoPedido estado) {
            return false;
        }
    }

    private static class FakeEstadoPedidoDAO
            implements IEstadoPedidoDAO {

        @Override
        public List<EstadoPedido> listarActivos() {
            return new ArrayList<>();
        }

        @Override
        public EstadoPedido consultarPorId(int id) {
            return null;
        }

        @Override
        public EstadoPedido consultarPorCodigo(String codigo) {
            return null;
        }
    }

    private static class FakeModalidadEntregaDAO
            implements IModalidadEntregaDAO {

        private final ModalidadEntrega modalidad;

        public FakeModalidadEntregaDAO(
                ModalidadEntrega modalidad) {
            this.modalidad = modalidad;
        }

        @Override
        public List<ModalidadEntrega> listarActivas() {
            List<ModalidadEntrega> lista = new ArrayList<>();
            lista.add(modalidad);
            return lista;
        }

        @Override
        public ModalidadEntrega consultarPorId(int id) {
            if (modalidad.getIdModalidad() == id) {
                return modalidad;
            }

            return null;
        }
    }*/
}
