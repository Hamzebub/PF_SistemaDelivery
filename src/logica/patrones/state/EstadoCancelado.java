package logica.patrones.state;

import entidad.AccionPedido;
import entidad.IEstadoPedido;
import java.util.Collections;
import java.util.List;

public class EstadoCancelado implements IEstadoPedido{
    @Override
    public IEstadoPedido cambiarEstado(AccionPedido accion) {

        throw new IllegalStateException(
            "El pedido está cancelado. No admite más transiciones."
        );
    }

    @Override
    public String getCodigo() {
        return "CANCELADO";
    }

    @Override
    public List<AccionPedido> obtenerAccionesDisponibles() {
        return Collections.emptyList();
    }
}
