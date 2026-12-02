package logica.patrones.state;

import entidad.AccionPedido;
import entidad.IEstadoPedido;
import java.util.Collections;
import java.util.List;

public class EstadoEnCamino implements IEstadoPedido {
    @Override
    public IEstadoPedido cambiarEstado(AccionPedido accion) {

        if (accion == null) {
            throw new IllegalArgumentException(
                "La acción no puede ser nula."
            );
        }

        if (accion == AccionPedido.ENTREGAR) {
            return new EstadoEntregado();
        }

        throw new IllegalStateException(
            "Acción no permitida desde el estado EN_CAMINO: " + accion
        );
    }

    @Override
    public String getCodigo() {
        return "EN_CAMINO";
    }

    @Override
    public List<AccionPedido> obtenerAccionesDisponibles() {
        return Collections.singletonList(
            AccionPedido.ENTREGAR
        );
    }
}
