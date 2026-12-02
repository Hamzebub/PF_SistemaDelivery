package entidad;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pedido {

    private int idPedido;
    private LocalDateTime fecha;
    private Cliente cliente;
    private IEstadoPedido estado;
    private ModalidadEntrega modalidad;
    private BigDecimal costoEntrega;
    private int tiempoEstimadoMinutos;
    private List<DetallePedido> detalles;

    public Pedido() {
        this.fecha = LocalDateTime.now();
        this.detalles = new ArrayList<>();
    }

    public Pedido(
            int idPedido,
            LocalDateTime fecha,
            Cliente cliente,
            IEstadoPedido estado,
            ModalidadEntrega modalidad,
            BigDecimal costoEntrega,
            int tiempoEstimadoMinutos,
            List<DetallePedido> detalles) {

        this.idPedido = idPedido;
        this.fecha = fecha;
        this.cliente = cliente;
        this.estado = estado;
        this.modalidad = modalidad;
        this.costoEntrega = costoEntrega;
        this.tiempoEstimadoMinutos = tiempoEstimadoMinutos;
        this.detalles = detalles != null
                ? new ArrayList<>(detalles)
                : new ArrayList<>();
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public IEstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(IEstadoPedido estado) {
        this.estado = estado;
    }

    public ModalidadEntrega getModalidad() {
        return modalidad;
    }

    public void setModalidad(ModalidadEntrega modalidad) {
        this.modalidad = modalidad;
    }

    public BigDecimal getCostoEntrega() {
        return costoEntrega;
    }

    public void setCostoEntrega(BigDecimal costoEntrega) {
        this.costoEntrega = costoEntrega;
    }

    public int getTiempoEstimadoMinutos() {
        return tiempoEstimadoMinutos;
    }

    public void setTiempoEstimadoMinutos(int tiempoEstimadoMinutos) {
        this.tiempoEstimadoMinutos = tiempoEstimadoMinutos;
    }

    public List<DetallePedido> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetallePedido> detalles) {
        this.detalles = detalles != null
                ? new ArrayList<>(detalles)
                : new ArrayList<>();
    }

    public void agregarDetalle(DetallePedido detalle) {

        if (detalle == null) {
            throw new IllegalArgumentException(
                    "El detalle no puede ser nulo."
            );
        }

        detalles.add(detalle);
    }

    public void eliminarDetalle(DetallePedido detalle) {

        if (detalle != null) {
            detalles.remove(detalle);
        }
    }

    public List<AccionPedido> obtenerAccionesDisponibles() {

        if (estado == null) {
            return new ArrayList<>();
        }

        return estado.obtenerAccionesDisponibles();
    }

}
