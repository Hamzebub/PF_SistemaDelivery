package dao;

import entidad.EstadoPedido;
import java.util.List;

public interface IEstadoPedidoDAO {
    List<EstadoPedido> listarActivos();

    EstadoPedido consultarPorId(int id);
    EstadoPedido consultarPorCodigo(String codigo);
}
