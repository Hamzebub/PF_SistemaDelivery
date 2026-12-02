package entidad;

import java.time.LocalDateTime;

public class HistorialEstadoPedido {

    private int idHistorial;
    private int idPedido;
    private EstadoPedido estado;
    private LocalDateTime fecha;
    private String observacion;

    public HistorialEstadoPedido(int idHistorial, int idPedido, EstadoPedido estado, LocalDateTime fecha, String observacion) {
        this.idHistorial = idHistorial;
        this.idPedido = idPedido;
        this.estado = estado;
        this.fecha = fecha;
        this.observacion = observacion;
    }

    public HistorialEstadoPedido() {
    }

    public int getIdHistorial() {
        return idHistorial;
    }

    public void setIdHistorial(int idHistorial) {
        this.idHistorial = idHistorial;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
    
    
}
