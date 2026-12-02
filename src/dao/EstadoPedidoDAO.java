package dao;

import conexion.Conexion;
import entidad.EstadoPedido;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EstadoPedidoDAO implements IEstadoPedidoDAO {

    @Override
    public List<EstadoPedido> listarActivos() {
        List<EstadoPedido> estados = new ArrayList<>();

        String sql = """
            SELECT IdEstado, Codigo, Nombre
            FROM EstadoPedido
            WHERE Activo = 1
            ORDER BY IdEstado
        """;

        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                EstadoPedido estado = new EstadoPedido();

                estado.setIdEstado(rs.getInt("IdEstado"));
                estado.setCodigo(rs.getString("Codigo"));
                estado.setNombre(rs.getString("Nombre"));

                estados.add(estado);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar estados: " + e.getMessage(), e
            );
        }

        return estados;
    }

    @Override
    public EstadoPedido consultarPorId(int id) {
        String sql = """
            SELECT IdEstado, Codigo, Nombre
            FROM EstadoPedido
            WHERE IdEstado = ?
        """;

        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    EstadoPedido estado = new EstadoPedido();

                    estado.setIdEstado(rs.getInt("IdEstado"));
                    estado.setCodigo(rs.getString("Codigo"));
                    estado.setNombre(rs.getString("Nombre"));

                    return estado;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al consultar estado: " + e.getMessage(), e
            );
        }
        return null;
    }

    @Override
    public EstadoPedido consultarPorCodigo(String codigo) {
        String sql = """
        SELECT IdEstado, Codigo, Nombre
        FROM EstadoPedido
        WHERE Codigo = ?
    """;

        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    EstadoPedido estado = new EstadoPedido();

                    estado.setIdEstado(rs.getInt("IdEstado"));
                    estado.setCodigo(rs.getString("Codigo"));
                    estado.setNombre(rs.getString("Nombre"));

                    return estado;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al consultar estado: " + e.getMessage(), e
            );
        }

        return null;
    }

}
