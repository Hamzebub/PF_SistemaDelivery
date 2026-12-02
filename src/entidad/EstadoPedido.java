package entidad;

public class EstadoPedido {
    private int idEstado;
    private String codigo;
    private String nombre;

    public EstadoPedido() {
    }

    public EstadoPedido(int idEstado, String codigo, String nombre) {
        this.idEstado = idEstado;
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public int getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(int idEstado) {
        this.idEstado = idEstado;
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
    
    
}
