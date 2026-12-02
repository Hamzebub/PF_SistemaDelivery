package logica.patrones.state;

import entidad.AccionPedido;
import entidad.IEstadoPedido;
import java.util.Collections;
import java.util.List;


public class EstadoEntregado implements IEstadoPedido {
    @Override
    public IEstadoPedido cambiarEstado(AccionPedido accion) {

        throw new IllegalStateException(
            "El pedido ya fue entregado. No admite más transiciones."
        );
    }

    @Override
    public String getCodigo() {
        return "ENTREGADO";
    }

    @Override
    public List<AccionPedido> obtenerAccionesDisponibles() {
        return Collections.emptyList();
    }
}
