package logica.patrones.strategy;

import entidad.ModalidadEntrega;
import java.math.BigDecimal;

public interface IModalidadEntrega {

    BigDecimal calcularCosto(ModalidadEntrega modalidad);

    int calcularTiempoEstimado(ModalidadEntrega modalidad);

    boolean validarCondicionesEntrega(ModalidadEntrega modalidad);

}
