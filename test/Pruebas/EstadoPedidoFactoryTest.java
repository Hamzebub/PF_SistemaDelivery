package Pruebas;

import entidad.EstadoPedido;
import entidad.IEstadoPedido;
import logica.patrones.state.EstadoPedidoFactory;
import static org.junit.Assert.*;
import org.junit.Test;

public class EstadoPedidoFactoryTest {
    
    private final EstadoPedidoFactory factory = new EstadoPedidoFactory();

    private EstadoPedido crearEstado(String codigo) {
        EstadoPedido estado = new EstadoPedido();
        estado.setCodigo(codigo);
        return estado;
    }

    @Test
    public void crearEstadoRegistrado() {
        IEstadoPedido estado = factory.crear(crearEstado("REGISTRADO"));
        assertEquals("REGISTRADO", estado.getCodigo());
    }

    @Test
    public void crearEstadoConfirmado() {
        IEstadoPedido estado = factory.crear(crearEstado("CONFIRMADO"));
        assertEquals("CONFIRMADO", estado.getCodigo());
    }

    @Test
    public void crearEstadoPreparacion() {
        IEstadoPedido estado = factory.crear(crearEstado("EN_PREPARACION"));
        assertEquals("EN_PREPARACION", estado.getCodigo());
    }

    @Test
    public void crearEstadoEnCamino() {
        IEstadoPedido estado = factory.crear(crearEstado("EN_CAMINO"));
        assertEquals("EN_CAMINO", estado.getCodigo());
    }

    @Test
    public void crearEstadoEntregado() {
        IEstadoPedido estado = factory.crear(crearEstado("ENTREGADO"));
        assertEquals("ENTREGADO", estado.getCodigo());
    }

    @Test
    public void crearEstadoCancelado() {
        IEstadoPedido estado = factory.crear(crearEstado("CANCELADO"));
        assertEquals("CANCELADO", estado.getCodigo());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarEstadoNulo() {
        factory.crear(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarCodigoNulo() {
        factory.crear(crearEstado(null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarCodigoVacio() {
        factory.crear(crearEstado(""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazarCodigoDesconocido() {
        factory.crear(crearEstado("PENDIENTE"));
    }
    
}
