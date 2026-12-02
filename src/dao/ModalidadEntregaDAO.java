package dao;

import conexion.Conexion;
import entidad.ModalidadEntrega;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ModalidadEntregaDAO implements IModalidadEntregaDAO {

    @Override
    public List<ModalidadEntrega> listarActivas() {
        List<ModalidadEntrega> modalidades = new ArrayList<>();

        String sql = """
            SELECT IdModalidad, Codigo, Nombre, Costo,
                   TiempoEstimadoMinutos, Activo
            FROM ModalidadEntrega
            WHERE Activo = 1
            ORDER BY IdModalidad
        """;

        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                ModalidadEntrega modalidad = new ModalidadEntrega();

                modalidad.setIdModalidad(rs.getInt("IdModalidad"));
                modalidad.setCodigo(rs.getString("Codigo"));
                modalidad.setNombre(rs.getString("Nombre"));
                modalidad.setCosto(rs.getBigDecimal("Costo"));
                modalidad.setTiempoEstimadoMinutos(
                        rs.getInt("TiempoEstimadoMinutos")
                );
                modalidad.setActivo(rs.getBoolean("Activo"));

                modalidades.add(modalidad);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar modalidades: " + e.getMessage(), e
            );
        }

        return modalidades;
    }

    @Override
    public ModalidadEntrega consultarPorId(int id) {
        String sql = """
            SELECT IdModalidad, Codigo, Nombre, Costo,
                   TiempoEstimadoMinutos, Activo
            FROM ModalidadEntrega
            WHERE IdModalidad = ?
        """;

        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    ModalidadEntrega modalidad = new ModalidadEntrega();

                    modalidad.setIdModalidad(rs.getInt("IdModalidad"));
                    modalidad.setCodigo(rs.getString("Codigo"));
                    modalidad.setNombre(rs.getString("Nombre"));
                    modalidad.setCosto(rs.getBigDecimal("Costo"));
                    modalidad.setTiempoEstimadoMinutos(
                            rs.getInt("TiempoEstimadoMinutos")
                    );
                    modalidad.setActivo(rs.getBoolean("Activo"));

                    return modalidad;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al consultar modalidad: " + e.getMessage(), e
            );
        }

        return null;
    }

}
