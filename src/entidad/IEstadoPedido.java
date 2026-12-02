package entidad;

import java.util.List;

/**
 *
 * @author Migue
 */
public interface IEstadoPedido {
    IEstadoPedido cambiarEstado(AccionPedido accion);
    String getCodigo();
    List<AccionPedido> obtenerAccionesDisponibles();
}
