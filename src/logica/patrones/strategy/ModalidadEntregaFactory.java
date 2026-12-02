package logica.patrones.strategy;

import entidad.ModalidadEntrega;
import java.util.HashMap;
import java.util.Map;


public class ModalidadEntregaFactory {
    private final Map<String, IModalidadEntrega> estrategias;

    public ModalidadEntregaFactory() {

        estrategias = new HashMap<>();

        registrarEstrategia("ESTANDAR", new EntregaEstandar());
        registrarEstrategia("EXPRESS", new EntregaExpress());
        registrarEstrategia("PRIORITARIA", new EntregaPrioritaria());
    } 

    public void registrarEstrategia(
            String codigo,
            IModalidadEntrega estrategia) {

        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El código de modalidad es obligatorio."
            );
        }

        if (estrategia == null) {
            throw new IllegalArgumentException(
                    "La estrategia no puede ser nula."
            );
        }

        estrategias.put(
                codigo.trim().toUpperCase(),
                estrategia
        );
    }

    public IModalidadEntrega crear(ModalidadEntrega modalidad) {

        if (modalidad == null) {
            throw new IllegalArgumentException(
                    "La modalidad no puede ser nula."
            );
        }

        String codigo = modalidad.getCodigo();

        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El código de modalidad no puede estar vacío."
            );
        }

        IModalidadEntrega estrategia =
                estrategias.get(codigo.trim().toUpperCase());

        if (estrategia == null) {
            throw new IllegalArgumentException(
                    "No existe una estrategia para la modalidad: "
                    + codigo
            );
        }

        return estrategia;
    }
}
