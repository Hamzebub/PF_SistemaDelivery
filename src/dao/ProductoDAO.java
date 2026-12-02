package dao;

import conexion.Conexion;
import entidad.Producto;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO implements IProductoDAO {

    @Override
    public boolean registrar(Producto producto) throws SQLException {

        validarProducto(producto);

        String sql = "INSERT INTO Producto "
                + "(Nombre, Descripcion, Precio, Activo) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection cn = obtenerConexion(); PreparedStatement ps = cn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setBigDecimal(3, producto.getPrecio());
            ps.setBoolean(4, producto.isActivo());

            int filas = ps.executeUpdate();

            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        producto.setIdProducto(rs.getInt(1));
                    }
                }
                return true;
            }

            return false;
        }
    }

    @Override
    public Producto consultarPorId(int idProducto) throws SQLException {

        String sql = "SELECT IdProducto, Nombre, Descripcion, "
                + "Precio, Activo "
                + "FROM Producto WHERE IdProducto = ?";

        try (Connection cn = obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idProducto);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
            }
        }

        return null;
    }

    @Override
    public List<Producto> listar() throws SQLException {

        List<Producto> productos = new ArrayList<>();

        String sql = "SELECT IdProducto, Nombre, Descripcion, "
                + "Precio, Activo "
                + "FROM Producto ORDER BY IdProducto";

        try (Connection cn = obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }

        return productos;
    }

    @Override
    public List<Producto> buscarPorNombre(String nombre)
            throws SQLException {

        List<Producto> productos = new ArrayList<>();

        if (nombre == null || nombre.trim().isEmpty()) {
            return productos;
        }

        String sql = "SELECT IdProducto, Nombre, Descripcion, "
                + "Precio, Activo "
                + "FROM Producto "
                + "WHERE Nombre LIKE ? "
                + "ORDER BY Nombre";

        try (Connection cn = obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, "%" + nombre.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapearProducto(rs));
                }
            }
        }

        return productos;
    }

    @Override
    public boolean actualizar(Producto producto) throws SQLException {

        validarProducto(producto);

        if (producto.getIdProducto() <= 0) {
            throw new IllegalArgumentException(
                    "El ID del producto no es válido."
            );
        }

        String sql = "UPDATE Producto SET "
                + "Nombre = ?, Descripcion = ?, Precio = ?, Activo = ? "
                + "WHERE IdProducto = ?";

        try (Connection cn = obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setBigDecimal(3, producto.getPrecio());
            ps.setBoolean(4, producto.isActivo());
            ps.setInt(5, producto.getIdProducto());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idProducto) throws SQLException {

        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El ID del producto no es válido."
            );
        }

        String sql = "UPDATE Producto SET Activo = 0 "
                + "WHERE IdProducto = ?";

        try (Connection cn = obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idProducto);

            return ps.executeUpdate() > 0;
        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {

        Producto producto = new Producto();

        producto.setIdProducto(rs.getInt("IdProducto"));
        producto.setNombre(rs.getString("Nombre"));
        producto.setDescripcion(rs.getString("Descripcion"));
        producto.setPrecio(rs.getBigDecimal("Precio"));
        producto.setActivo(rs.getBoolean("Activo"));

        return producto;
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

        if (producto.getNombre().trim().length() > 100) {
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

        if (producto.getPrecio() == null
                || producto.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "El precio del producto no es válido."
            );
        }

        if (producto.getPrecio().scale() > 2
                || producto.getPrecio().precision() > 10) {
            throw new IllegalArgumentException(
                    "El precio debe tener máximo 10 dígitos y 2 decimales."
            );
        }
    }

    private Connection obtenerConexion() throws SQLException {

        Connection cn = Conexion.obtenerConexion();

        if (cn == null) {
            throw new SQLException(
                    "No se pudo establecer la conexión con SQL Server."
            );
        }

        return cn;
    }
}
