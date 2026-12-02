package logica.patrones.state;

import entidad.AccionPedido;
import entidad.IEstadoPedido;
import java.util.Arrays;
import java.util.List;

public class EstadoConfirmado implements IEstadoPedido{
    @Override
    public IEstadoPedido cambiarEstado(AccionPedido accion) {

        if (accion == null) {
            throw new IllegalArgumentException(
                "La acción no puede ser nula."
            );
        }

        switch (accion) {
            case INICIAR_PREPARACION:
                return new EstadoPreparacion();

            case CANCELAR:
                return new EstadoCancelado();

            default:
                throw new IllegalStateException(
                    "Acción no permitida desde el estado CONFIRMADO: "
                    + accion
                );
        }
    }

    @Override
    public String getCodigo() {
        return "CONFIRMADO";
    }

    @Override
    public List<AccionPedido> obtenerAccionesDisponibles() {
        return Arrays.asList(
            AccionPedido.INICIAR_PREPARACION,
            AccionPedido.CANCELAR
        );
    }
}
