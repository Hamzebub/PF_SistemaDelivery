package Pruebas;

import entidad.AccionPedido;
import entidad.IEstadoPedido;
import logica.patrones.state.EstadoCancelado;
import logica.patrones.state.EstadoConfirmado;
import logica.patrones.state.EstadoEnCamino;
import logica.patrones.state.EstadoEntregado;
import logica.patrones.state.EstadoPreparacion;
import logica.patrones.state.EstadoRegistrado;
import static org.junit.Assert.*;
import org.junit.Test;

public class EstadoPedidoTest {
    @Test
    public void testTransicionRegistradoAConfirmado() {

        IEstadoPedido estado = new EstadoRegistrado();

        estado = estado.cambiarEstado(AccionPedido.CONFIRMAR);

        assertEquals("CONFIRMADO", estado.getCodigo());
    }

    @Test
    public void testTransicionConfirmadoAPreparacion() {

        IEstadoPedido estado = new EstadoConfirmado();

        estado = estado.cambiarEstado(
                AccionPedido.INICIAR_PREPARACION
        );

        assertEquals("EN_PREPARACION", estado.getCodigo());
    }

    @Test
    public void testTransicionPreparacionAEnCamino() {

        IEstadoPedido estado = new EstadoPreparacion();

        estado = estado.cambiarEstado(AccionPedido.ENVIAR);

        assertEquals("EN_CAMINO", estado.getCodigo());
    }

    @Test
    public void testTransicionEnCaminoAEntregado() {

        IEstadoPedido estado = new EstadoEnCamino();

        estado = estado.cambiarEstado(AccionPedido.ENTREGAR);

        assertEquals("ENTREGADO", estado.getCodigo());
    }

    @Test
    public void testCancelarPedidoRegistrado() {

        IEstadoPedido estado = new EstadoRegistrado();

        estado = estado.cambiarEstado(AccionPedido.CANCELAR);

        assertEquals("CANCELADO", estado.getCodigo());
    }

    @Test
    public void testCancelarPedidoConfirmado() {

        IEstadoPedido estado = new EstadoConfirmado();

        estado = estado.cambiarEstado(AccionPedido.CANCELAR);

        assertEquals("CANCELADO", estado.getCodigo());
    }

    @Test
    public void testCancelarPedidoEnPreparacion() {

        IEstadoPedido estado = new EstadoPreparacion();

        estado = estado.cambiarEstado(AccionPedido.CANCELAR);

        assertEquals("CANCELADO", estado.getCodigo());
    }

    @Test(expected = IllegalStateException.class)
    public void testNoPermitirEnviarPedidoRegistrado() {

        IEstadoPedido estado = new EstadoRegistrado();

        estado.cambiarEstado(AccionPedido.ENVIAR);
    }

    @Test(expected = IllegalStateException.class)
    public void testNoPermitirEntregarPedidoConfirmado() {

        IEstadoPedido estado = new EstadoConfirmado();

        estado.cambiarEstado(AccionPedido.ENTREGAR);
    }

    @Test(expected = IllegalStateException.class)
    public void testNoPermitirCancelarPedidoEnCamino() {

        IEstadoPedido estado = new EstadoEnCamino();

        estado.cambiarEstado(AccionPedido.CANCELAR);
    }

    @Test
    public void testEstadoEntregadoNoTieneAcciones() {

        IEstadoPedido estado = new EstadoEntregado();

        assertTrue(
                estado.obtenerAccionesDisponibles().isEmpty()
        );
    }

    @Test
    public void testEstadoCanceladoNoTieneAcciones() {

        IEstadoPedido estado = new EstadoCancelado();

        assertTrue(
                estado.obtenerAccionesDisponibles().isEmpty()
        );
    }

    @Test
    public void testEstadoRegistradoTieneAccionesDisponibles() {

        IEstadoPedido estado = new EstadoRegistrado();

        assertEquals(
                2,
                estado.obtenerAccionesDisponibles().size()
        );

        assertTrue(
                estado.obtenerAccionesDisponibles().contains(
                        AccionPedido.CONFIRMAR
                )
        );

        assertTrue(
                estado.obtenerAccionesDisponibles().contains(
                        AccionPedido.CANCELAR
                )
        );
    }
}
