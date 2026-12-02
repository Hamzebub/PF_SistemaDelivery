package logica;

import dao.IEstadoPedidoDAO;
import entidad.EstadoPedido;
import java.util.List;

public class ServicioEstadoPedido {
    private final IEstadoPedidoDAO estadoDAO;

    public ServicioEstadoPedido(IEstadoPedidoDAO estadoDAO) {

        if (estadoDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de estado de pedido es obligatorio."
            );
        }

        this.estadoDAO = estadoDAO;
    }

    public List<EstadoPedido> listarActivos() {
        return estadoDAO.listarActivos();
    }

    public EstadoPedido consultarPorId(short idEstado) {

        if (idEstado <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de estado debe ser mayor que cero."
            );
        }

        return estadoDAO.consultarPorId(idEstado);
    }
}
