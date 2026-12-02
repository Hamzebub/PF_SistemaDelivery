package logica.patrones.state;

import entidad.EstadoPedido;
import entidad.IEstadoPedido;
import entidad.IEstadoPedidoFactory;

public class EstadoPedidoFactory implements IEstadoPedidoFactory {
    
    @Override
    public IEstadoPedido crear(EstadoPedido estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                "El estado del pedido no puede ser nulo."
            );
        }

        String codigo = estado.getCodigo();

        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "El código del estado del pedido no puede estar vacío."
            );
        }

        switch (codigo.trim().toUpperCase()) {

            case "REGISTRADO":
                return new EstadoRegistrado();

            case "CONFIRMADO":
                return new EstadoConfirmado();

            case "EN_PREPARACION":
                return new EstadoPreparacion();

            case "EN_CAMINO":
                return new EstadoEnCamino();

            case "ENTREGADO":
                return new EstadoEntregado();

            case "CANCELADO":
                return new EstadoCancelado();

            default:
                throw new IllegalArgumentException(
                    "No existe una implementación para el estado: " + codigo
                );
        }
    }

}
