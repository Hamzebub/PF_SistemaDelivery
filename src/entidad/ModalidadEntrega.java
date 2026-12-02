package entidad;

import java.math.BigDecimal;

public class ModalidadEntrega {
    private int idModalidad;
    private String codigo;
    private String nombre;
    private BigDecimal costo;
    private int tiempoEstimadoMinutos;
    private boolean activo;

    public ModalidadEntrega() {
    }

    public ModalidadEntrega(int idModalidad, String codigo, String nombre, BigDecimal costo, int tiempoEstimadoMinutos, boolean activo) {
        this.idModalidad = idModalidad;
        this.codigo = codigo;
        this.nombre = nombre;
        this.costo = costo;
        this.tiempoEstimadoMinutos = tiempoEstimadoMinutos;
        this.activo = activo;
    }

    public int getIdModalidad() {
        return idModalidad;
    }

    public void setIdModalidad(int idModalidad) {
        this.idModalidad = idModalidad;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public void setCosto(BigDecimal costo) {
        this.costo = costo;
    }

    public int getTiempoEstimadoMinutos() {
        return tiempoEstimadoMinutos;
    }

    public void setTiempoEstimadoMinutos(int tiempoEstimadoMinutos) {
        this.tiempoEstimadoMinutos = tiempoEstimadoMinutos;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
    
    
    
}
