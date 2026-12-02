package util;

import java.awt.Component;
import javax.swing.JOptionPane;

public class UtilidadUI {
    public static void mostrarError(
            Component componente,
            String mensaje,
            Exception ex) {

        JOptionPane.showMessageDialog(
                componente,
                mensaje + "\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void mostrarInformacion(
            Component componente,
            String mensaje) {

        JOptionPane.showMessageDialog(
                componente,
                mensaje,
                "Información",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public static void mostrarAdvertencia(
            Component componente,
            String mensaje) {

        JOptionPane.showMessageDialog(
                componente,
                mensaje,
                "Advertencia",
                JOptionPane.WARNING_MESSAGE
        );
    }

    public static boolean confirmar(
            Component componente,
            String mensaje) {

        int respuesta = JOptionPane.showConfirmDialog(
                componente,
                mensaje,
                "Confirmar operación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        return respuesta == JOptionPane.YES_OPTION;
    }
    
    public static <T> T seleccionarOpcion(
        Component componente,
        String mensaje,
        String titulo,
        T[] opciones) {

    if (opciones == null || opciones.length == 0) {
        return null;
    }

    @SuppressWarnings("unchecked")
    T seleccion = (T) javax.swing.JOptionPane.showInputDialog(
            componente,
            mensaje,
            titulo,
            javax.swing.JOptionPane.QUESTION_MESSAGE,
            null,
            opciones,
            opciones[0]
    );

    return seleccion;
}
}
