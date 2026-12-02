package dao;

import entidad.Producto;
import java.util.List;
import java.sql.*;

public interface IProductoDAO {
    
    boolean registrar(Producto producto) throws SQLException;

    Producto consultarPorId(int idProducto) throws SQLException;

    List<Producto> listar() throws SQLException;

    List<Producto> buscarPorNombre(String nombre) throws SQLException;

    boolean actualizar(Producto producto) throws SQLException;

    boolean eliminar(int idProducto) throws SQLException;
}
