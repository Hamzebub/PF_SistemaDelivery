package dao;

import entidad.EstadoPedido;
import entidad.HistorialEstadoPedido;
import entidad.Pedido;
import java.util.List;

public interface IPedidoDAO {
     boolean registrar(Pedido pedido);

    Pedido consultar(int id);

    List<Pedido> listar();
    boolean actualizar(Pedido pedido);
    
    boolean actualizarEstado(int id, EstadoPedido estado);
    List<HistorialEstadoPedido> listarHistorialEstados(int idPedido);
    
}
