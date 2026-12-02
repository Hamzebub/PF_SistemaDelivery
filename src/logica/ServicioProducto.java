package logica;

import dao.*;
import entidad.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

public class ServicioProducto {
    private final IProductoDAO productoDAO;

    public ServicioProducto(IProductoDAO productoDAO) {

        if (productoDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de producto es obligatorio."
            );
        }

        this.productoDAO = productoDAO;
    }

    public boolean registrar(Producto producto) throws SQLException {

        validarProducto(producto);

        producto.setActivo(true);

        return productoDAO.registrar(producto);
    }

    public Producto consultarPorId(int idProducto) throws SQLException {

        validarId(idProducto);

        return productoDAO.consultarPorId(idProducto);
    }

    public List<Producto> listar() throws SQLException {

        return productoDAO.listar();
    }

    public List<Producto> buscarPorNombre(String nombre)
            throws SQLException {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe ingresar un nombre para buscar."
            );
        }

        return productoDAO.buscarPorNombre(nombre.trim());
    }

    public boolean actualizar(Producto producto) throws SQLException {

        validarProducto(producto);
        validarId(producto.getIdProducto());

        return productoDAO.actualizar(producto);
    }

    public boolean eliminar(int idProducto) throws SQLException {

        validarId(idProducto);

        return productoDAO.eliminar(idProducto);
    }

    private void validarProducto(Producto producto) {

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto es obligatorio."
            );
        }

        if (producto.getNombre() == null
                || producto.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del producto es obligatorio."
            );
        }

        if (producto.getNombre().length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 100 caracteres."
            );
        }

        if (producto.getDescripcion() != null
                && producto.getDescripcion().length() > 250) {
            throw new IllegalArgumentException(
                    "La descripción no puede superar los 250 caracteres."
            );
        }

        BigDecimal precio = producto.getPrecio();

        if (precio == null || precio.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "El precio debe ser mayor o igual a cero."
            );
        }

        if (precio.scale() > 2 || precio.precision() > 10) {
            throw new IllegalArgumentException(
                    "El precio no cumple el formato DECIMAL(10,2)."
            );
        }
    }

    private void validarId(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser mayor que cero."
            );
        }
    }
}
