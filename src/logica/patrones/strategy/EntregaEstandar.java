package logica.patrones.strategy;

import entidad.ModalidadEntrega;
import java.math.BigDecimal;

public class EntregaEstandar implements IModalidadEntrega{
     @Override
    public BigDecimal calcularCosto(ModalidadEntrega modalidad) {

        validarModalidad(modalidad);

        return modalidad.getCosto();
    }

    @Override
    public int calcularTiempoEstimado(ModalidadEntrega modalidad) {

        validarModalidad(modalidad);

        return modalidad.getTiempoEstimadoMinutos();
    }

    @Override
    public boolean validarCondicionesEntrega(ModalidadEntrega modalidad) {

        return modalidad != null
                && modalidad.isActivo()
                && modalidad.getCosto() != null
                && modalidad.getCosto().compareTo(BigDecimal.ZERO) >= 0
                && modalidad.getTiempoEstimadoMinutos() > 0;
    }

    private void validarModalidad(ModalidadEntrega modalidad) {

        if (!validarCondicionesEntrega(modalidad)) {
            throw new IllegalArgumentException(
                    "La modalidad estándar no tiene una configuración válida."
            );
        }
    }
}
