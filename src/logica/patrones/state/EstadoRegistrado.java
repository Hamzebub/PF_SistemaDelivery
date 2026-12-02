package logica.patrones.state;

import entidad.AccionPedido;
import entidad.IEstadoPedido;
import java.util.Arrays;
import java.util.List;

public class EstadoRegistrado implements IEstadoPedido{
     @Override
    public IEstadoPedido cambiarEstado(AccionPedido accion) {

        if (accion == null) {
            throw new IllegalArgumentException(
                "La acción no puede ser nula."
            );
        }

        switch (accion) {
            case CONFIRMAR:
                return new EstadoConfirmado();

            case CANCELAR:
                return new EstadoCancelado();

            default:
                throw new IllegalStateException(
                    "Acción no permitida desde el estado REGISTRADO: "
                    + accion
                );
        }
    }

    @Override
    public String getCodigo() {
        return "REGISTRADO";
    }

    @Override
    public List<AccionPedido> obtenerAccionesDisponibles() {
        return Arrays.asList(
            AccionPedido.CONFIRMAR,
            AccionPedido.CANCELAR
        );
    }
}
