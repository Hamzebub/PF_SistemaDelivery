package logica;

import dao.IModalidadEntregaDAO;
import entidad.ModalidadEntrega;
import java.util.List;

public class ServicioModalidadEntrega {
    private final IModalidadEntregaDAO modalidadDAO;

    public ServicioModalidadEntrega(IModalidadEntregaDAO modalidadDAO) {

        if (modalidadDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de modalidad de entrega es obligatorio."
            );
        }

        this.modalidadDAO = modalidadDAO;
    }

    public List<ModalidadEntrega> listarActivas() {
        return modalidadDAO.listarActivas();
    }

    public ModalidadEntrega consultarPorId(int idModalidad) {

        if (idModalidad <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de modalidad debe ser mayor que cero."
            );
        }

        return modalidadDAO.consultarPorId(idModalidad);
    }
}
