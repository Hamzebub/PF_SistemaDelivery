
package Pruebas;

import entidad.ModalidadEntrega;
import java.math.BigDecimal;
import logica.patrones.strategy.*;
import static org.junit.Assert.*;
import org.junit.Test;

public class ModalidadEntregaFactoryTest {
    private ModalidadEntrega crearModalidad(
            int id,
            String codigo,
            String nombre,
            String costo,
            int tiempo) {

        ModalidadEntrega modalidad = new ModalidadEntrega();

        modalidad.setIdModalidad(id);
        modalidad.setCodigo(codigo);
        modalidad.setNombre(nombre);
        modalidad.setCosto(new BigDecimal(costo));
        modalidad.setTiempoEstimadoMinutos(tiempo);
        modalidad.setActivo(true);

        return modalidad;
    }

    @Test
    public void debeSeleccionarEntregaEstandar() {

        ModalidadEntregaFactory factory = new ModalidadEntregaFactory();

        ModalidadEntrega modalidad = crearModalidad(
            1, "ESTANDAR", "Entrega estándar", "5.00", 60
        );

        IModalidadEntrega estrategia = factory.crear(modalidad);

        assertTrue(estrategia instanceof EntregaEstandar);
    }

    @Test
    public void debeSeleccionarEntregaExpress() {

        ModalidadEntregaFactory factory = new ModalidadEntregaFactory();

        ModalidadEntrega modalidad = crearModalidad(
            2, "EXPRESS", "Entrega express", "10.00", 25
        );

        IModalidadEntrega estrategia = factory.crear(modalidad);

        assertTrue(estrategia instanceof EntregaExpress);
    }

    @Test
    public void debeObtenerCostoYTiempoDeModalidadEstandar() {

        ModalidadEntregaFactory factory = new ModalidadEntregaFactory();

        ModalidadEntrega modalidad = crearModalidad(
            1, "ESTANDAR", "Entrega estándar", "5.00", 60
        );

        IModalidadEntrega estrategia = factory.crear(modalidad);

        assertEquals(
            0,
            new BigDecimal("5.00").compareTo(
                estrategia.calcularCosto(modalidad)
            )
        );

        assertEquals(
            60,
            estrategia.calcularTiempoEstimado(modalidad)
        );
    }

    @Test
    public void debeObtenerCostoYTiempoDeModalidadExpress() {

        ModalidadEntregaFactory factory = new ModalidadEntregaFactory();

        ModalidadEntrega modalidad = crearModalidad(
            2, "EXPRESS", "Entrega express", "10.00", 25
        );

        IModalidadEntrega estrategia = factory.crear(modalidad);

        assertEquals(
            0,
            new BigDecimal("10.00").compareTo(
                estrategia.calcularCosto(modalidad)
            )
        );

        assertEquals(
            25,
            estrategia.calcularTiempoEstimado(modalidad)
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void noDebeAceptarModalidadSinCodigoRegistrado() {

        ModalidadEntregaFactory factory = new ModalidadEntregaFactory();

        ModalidadEntrega modalidad = crearModalidad(
            3, "NO_REGISTRADA", "Otra modalidad", "15.00", 20
        );

        factory.crear(modalidad);
    }

    @Test(expected = IllegalArgumentException.class)
    public void noDebeAceptarModalidadNula() {

        ModalidadEntregaFactory factory = new ModalidadEntregaFactory();

        factory.crear(null);
    }

    @Test
    public void debePermitirRegistrarUnaNuevaEstrategia() {

        ModalidadEntregaFactory factory = new ModalidadEntregaFactory();

        IModalidadEntrega nuevaEstrategia = new EntregaEstandar();

        factory.registrarEstrategia("PROGRAMADA", nuevaEstrategia);

        ModalidadEntrega modalidad = crearModalidad(
            3, "PROGRAMADA", "Entrega programada", "8.00", 120
        );

        assertSame(nuevaEstrategia, factory.crear(modalidad));
    }
}
