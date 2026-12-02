package dao;

import entidad.ModalidadEntrega;
import java.util.List;

public interface IModalidadEntregaDAO {
    List<ModalidadEntrega> listarActivas();

    ModalidadEntrega consultarPorId(int id);
}
