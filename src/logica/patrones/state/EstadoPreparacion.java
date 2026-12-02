package logica.patrones.state;

import entidad.AccionPedido;
import entidad.IEstadoPedido;
import java.util.Arrays;
import java.util.List;

public class EstadoPreparacion implements IEstadoPedido {
    @Override
    public IEstadoPedido cambiarEstado(AccionPedido accion) {

        if (accion == null) {
            throw new IllegalArgumentException(
                "La acción no puede ser nula."
            );
        }

        switch (accion) {
            case ENVIAR:
                return new EstadoEnCamino();

            case CANCELAR:
                return new EstadoCancelado();

            default:
                throw new IllegalStateException(
                    "Acción no permitida desde el estado EN_PREPARACION: "
                    + accion
                );
        }
    }

    @Override
    public String getCodigo() {
        return "EN_PREPARACION";
    }

    @Override
    public List<AccionPedido> obtenerAccionesDisponibles() {
        return Arrays.asList(
            AccionPedido.ENVIAR,
            AccionPedido.CANCELAR
        );
    }
}
