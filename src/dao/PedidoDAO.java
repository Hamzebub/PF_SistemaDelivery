package dao;

import conexion.Conexion;
import entidad.Cliente;
import entidad.DetallePedido;
import entidad.EstadoPedido;
import entidad.HistorialEstadoPedido;
import entidad.IEstadoPedidoFactory;
import entidad.ModalidadEntrega;
import entidad.Pedido;
import entidad.Producto;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO implements IPedidoDAO {

    private final IEstadoPedidoFactory estadoFactory;

    public PedidoDAO(IEstadoPedidoFactory estadoFactory) {

        if (estadoFactory == null) {
            throw new IllegalArgumentException(
                    "La fábrica de estados no puede ser nula."
            );
        }

        this.estadoFactory = estadoFactory;
    }

    @Override
    public boolean registrar(Pedido pedido) {

        String sqlPedido = """
            INSERT INTO Pedido (
                Fecha,
                IdCliente,
                IdEstado,
                IdModalidad,
                CostoEntrega,
                TiempoEstimadoMinutos
            )
            VALUES (
                ?, ?,
                (SELECT IdEstado FROM EstadoPedido WHERE Codigo = ?),
                ?, ?, ?
            )
        """;

        String sqlDetalle = """
            INSERT INTO DetallePedido (
                IdPedido,
                IdProducto,
                Cantidad,
                PrecioUnitario
            )
            VALUES (?, ?, ?, ?)
        """;

        String sqlHistorial = """
            INSERT INTO HistorialEstadoPedido (
                IdPedido,
                IdEstado,
                FechaCambio,
                Observacion
            )
            VALUES (
                ?,
                (SELECT IdEstado FROM EstadoPedido WHERE Codigo = ?),
                GETDATE(),
                ?
            )
        """;

        try (Connection cn = Conexion.obtenerConexion()) {

            if (cn == null) {
                throw new SQLException(
                        "No se pudo establecer la conexión."
                );
            }

            cn.setAutoCommit(false);

            try {

                int idPedido;

                // Registrar la cabecera del pedido.
                try (PreparedStatement ps = cn.prepareStatement(
                        sqlPedido,
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setTimestamp(
                            1,
                            Timestamp.valueOf(pedido.getFecha())
                    );

                    ps.setInt(
                            2,
                            pedido.getCliente().getIdCliente()
                    );

                    ps.setString(
                            3,
                            pedido.getEstado().getCodigo()
                    );

                    ps.setInt(
                            4,
                            pedido.getModalidad().getIdModalidad()
                    );

                    ps.setBigDecimal(
                            5,
                            pedido.getCostoEntrega()
                    );

                    ps.setInt(
                            6,
                            pedido.getTiempoEstimadoMinutos()
                    );

                    int filas = ps.executeUpdate();

                    if (filas == 0) {
                        cn.rollback();
                        return false;
                    }

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            cn.rollback();
                            return false;
                        }

                        idPedido = rs.getInt(1);
                    }
                }

                // Registrar los detalles del pedido.
                try (PreparedStatement ps = cn.prepareStatement(
                        sqlDetalle)) {

                    for (DetallePedido detalle : pedido.getDetalles()) {

                        ps.setInt(1, idPedido);

                        ps.setInt(
                                2,
                                detalle.getProducto().getIdProducto()
                        );

                        ps.setInt(
                                3,
                                detalle.getCantidad()
                        );

                        ps.setBigDecimal(
                                4,
                                detalle.getPrecioUnitario()
                        );

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                // Registrar el estado inicial en el historial.
                try (PreparedStatement ps = cn.prepareStatement(
                        sqlHistorial)) {

                    ps.setInt(1, idPedido);

                    ps.setString(
                            2,
                            pedido.getEstado().getCodigo()
                    );

                    ps.setString(
                            3,
                            "Registro del pedido"
                    );

                    ps.executeUpdate();
                }

                cn.commit();

                pedido.setIdPedido(idPedido);

                return true;

            } catch (SQLException | RuntimeException ex) {

                rollback(cn, ex);

                throw ex;
            }

        } catch (SQLException ex) {

            throw new RuntimeException(
                    "Error al registrar el pedido.",
                    ex
            );
        }
    }

    @Override
    public Pedido consultar(int id) {

        String sqlPedido = """
            SELECT
                p.IdPedido,
                p.Fecha,
                p.CostoEntrega,
                p.TiempoEstimadoMinutos,

                c.IdCliente,
                c.Nombres,
                c.Apellidos,
                c.Telefono,
                c.Direccion,

                e.IdEstado,
                e.Codigo AS CodigoEstado,
                e.Nombre AS NombreEstado,

                m.IdModalidad,
                m.Codigo AS CodigoModalidad,
                m.Nombre AS NombreModalidad,
                m.Costo AS CostoModalidad,
                m.TiempoEstimadoMinutos AS TiempoModalidad,
                m.Activo AS ModalidadActiva

            FROM Pedido p

            INNER JOIN Cliente c
                ON p.IdCliente = c.IdCliente

            INNER JOIN EstadoPedido e
                ON p.IdEstado = e.IdEstado

            INNER JOIN ModalidadEntrega m
                ON p.IdModalidad = m.IdModalidad

            WHERE p.IdPedido = ?
        """;

        String sqlDetalles = """
            SELECT
                d.IdDetalle,
                d.Cantidad,
                d.PrecioUnitario,

                p.IdProducto,
                p.Nombre,
                p.Descripcion,
                p.Precio,
                p.Activo

            FROM DetallePedido d

            INNER JOIN Producto p
                ON d.IdProducto = p.IdProducto

            WHERE d.IdPedido = ?
        """;

        try (Connection cn = Conexion.obtenerConexion()) {

            if (cn == null) {
                throw new SQLException(
                        "No se pudo establecer la conexión."
                );
            }

            Pedido pedido;

            // Consultar la cabecera del pedido.
            try (PreparedStatement ps = cn.prepareStatement(sqlPedido)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return null;
                    }

                    // Recuperar cliente.
                    Cliente cliente = new Cliente();

                    cliente.setIdCliente(rs.getInt("IdCliente"));
                    cliente.setNombres(rs.getString("Nombres"));
                    cliente.setApellidos(rs.getString("Apellidos"));
                    cliente.setTelefono(rs.getString("Telefono"));
                    cliente.setDireccion(rs.getString("Direccion"));

                    // Recuperar estado.
                    EstadoPedido estadoBD = new EstadoPedido();

                    estadoBD.setIdEstado(rs.getInt("IdEstado"));
                    estadoBD.setCodigo(rs.getString("CodigoEstado"));
                    estadoBD.setNombre(rs.getString("NombreEstado"));

                    // Recuperar modalidad.
                    ModalidadEntrega modalidad = new ModalidadEntrega();

                    modalidad.setIdModalidad(
                            rs.getInt("IdModalidad")
                    );

                    modalidad.setCodigo(
                            rs.getString("CodigoModalidad")
                    );

                    modalidad.setNombre(
                            rs.getString("NombreModalidad")
                    );

                    modalidad.setCosto(
                            rs.getBigDecimal("CostoModalidad")
                    );

                    modalidad.setTiempoEstimadoMinutos(
                            rs.getInt("TiempoModalidad")
                    );

                    modalidad.setActivo(
                            rs.getBoolean("ModalidadActiva")
                    );

                    // Construir pedido.
                    pedido = new Pedido();

                    pedido.setIdPedido(rs.getInt("IdPedido"));

                    Timestamp fecha = rs.getTimestamp("Fecha");

                    if (fecha != null) {
                        pedido.setFecha(fecha.toLocalDateTime());
                    }

                    pedido.setCliente(cliente);

                    // Convertir estado de BD en objeto State.
                    pedido.setEstado(
                            estadoFactory.crear(estadoBD)
                    );

                    pedido.setModalidad(modalidad);

                    pedido.setCostoEntrega(
                            rs.getBigDecimal("CostoEntrega")
                    );

                    pedido.setTiempoEstimadoMinutos(
                            rs.getInt("TiempoEstimadoMinutos")
                    );
                }
            }

            // Consultar detalles y productos.
            List<DetallePedido> detalles = new ArrayList<>();

            try (PreparedStatement ps = cn.prepareStatement(sqlDetalles)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        Producto producto = new Producto();

                        producto.setIdProducto(
                                rs.getInt("IdProducto")
                        );

                        producto.setNombre(
                                rs.getString("Nombre")
                        );

                        producto.setDescripcion(
                                rs.getString("Descripcion")
                        );

                        producto.setPrecio(
                                rs.getBigDecimal("Precio")
                        );

                        producto.setActivo(
                                rs.getBoolean("Activo")
                        );

                        // Recuperar detalle.
                        DetallePedido detalle = new DetallePedido();

                        detalle.setIdDetalle(
                                rs.getInt("IdDetalle")
                        );

                        detalle.setProducto(producto);

                        detalle.setCantidad(
                                rs.getInt("Cantidad")
                        );

                        detalle.setPrecioUnitario(
                                rs.getBigDecimal("PrecioUnitario")
                        );

                        detalle.calcularSubtotal();

                        detalles.add(detalle);
                    }
                }
            }

            pedido.setDetalles(detalles);

            return pedido;

        } catch (SQLException | IllegalArgumentException ex) {

            throw new RuntimeException(
                    "Error al consultar el pedido.",
                    ex
            );
        }
    }

    @Override
    public boolean actualizarEstado(int id, EstadoPedido estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado no puede ser nulo."
            );
        }

        String sqlActualizar = """
            UPDATE Pedido
            SET IdEstado = ?
            WHERE IdPedido = ?
        """;

        String sqlHistorial = """
            INSERT INTO HistorialEstadoPedido (
                IdPedido,
                IdEstado,
                FechaCambio,
                Observacion
            )
            VALUES (?, ?, GETDATE(), ?)
        """;

        try (Connection cn = Conexion.obtenerConexion()) {

            if (cn == null) {
                throw new SQLException(
                        "No se pudo establecer la conexión."
                );
            }

            cn.setAutoCommit(false);

            try {

                // Actualizar estado actual del pedido.
                try (PreparedStatement ps = cn.prepareStatement(
                        sqlActualizar)) {

                    ps.setInt(1, estado.getIdEstado());
                    ps.setInt(2, id);

                    int filas = ps.executeUpdate();

                    if (filas == 0) {
                        cn.rollback();
                        return false;
                    }
                }

                // Guardar el cambio en el historial.
                try (PreparedStatement ps = cn.prepareStatement(
                        sqlHistorial)) {

                    ps.setInt(1, id);
                    ps.setInt(2, estado.getIdEstado());

                    ps.setString(
                            3,
                            "Cambio de estado a " + estado.getNombre()
                    );

                    ps.executeUpdate();
                }

                cn.commit();

                return true;

            } catch (SQLException | RuntimeException ex) {

                rollback(cn, ex);

                throw ex;
            }

        } catch (SQLException ex) {

            throw new RuntimeException(
                    "Error al actualizar el estado del pedido.",
                    ex
            );
        }
    }

    private void rollback(Connection cn, Exception ex) {

        try {
            cn.rollback();
        } catch (SQLException errorRollback) {
            ex.addSuppressed(errorRollback);
        }
    }

    @Override
    public List<Pedido> listar() {

        String sql = """
        SELECT IdPedido
        FROM Pedido
        ORDER BY Fecha DESC, IdPedido DESC
    """;

        List<Integer> ids = new ArrayList<>();
        List<Pedido> pedidos = new ArrayList<>();

        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ids.add(rs.getInt("IdPedido"));
            }

        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Error al listar los pedidos.", ex);
        }

        for (int id : ids) {
            Pedido pedido = consultar(id);

            if (pedido != null) {
                pedidos.add(pedido);
            }
        }

        return pedidos;
    }

    @Override
    public boolean actualizar(Pedido pedido) {

        String sqlPedido = """
        UPDATE Pedido
        SET
            IdCliente = ?,
            IdModalidad = ?,
            CostoEntrega = ?,
            TiempoEstimadoMinutos = ?
        WHERE IdPedido = ?
        AND IdEstado = (
            SELECT IdEstado
            FROM EstadoPedido
            WHERE Codigo = 'REGISTRADO'
        )
    """;

        String sqlEliminarDetalles = """
        DELETE FROM DetallePedido
        WHERE IdPedido = ?
    """;

        String sqlDetalle = """
        INSERT INTO DetallePedido (
            IdPedido,
            IdProducto,
            Cantidad,
            PrecioUnitario
        )
        VALUES (?, ?, ?, ?)
    """;

        try (Connection cn = Conexion.obtenerConexion()) {

            if (cn == null) {
                throw new SQLException(
                        "No se pudo establecer la conexión."
                );
            }

            cn.setAutoCommit(false);

            try {

                // Actualizar la cabecera del pedido.
                try (PreparedStatement ps = cn.prepareStatement(sqlPedido)) {

                    ps.setInt(
                            1,
                            pedido.getCliente().getIdCliente()
                    );

                    ps.setInt(
                            2,
                            pedido.getModalidad().getIdModalidad()
                    );

                    ps.setBigDecimal(
                            3,
                            pedido.getCostoEntrega()
                    );

                    ps.setInt(
                            4,
                            pedido.getTiempoEstimadoMinutos()
                    );

                    ps.setInt(
                            5,
                            pedido.getIdPedido()
                    );

                    int filas = ps.executeUpdate();

                    if (filas == 0) {
                        cn.rollback();
                        return false;
                    }
                }

                // Eliminar los detalles anteriores.
                try (PreparedStatement ps = cn.prepareStatement(
                        sqlEliminarDetalles)) {

                    ps.setInt(1, pedido.getIdPedido());
                    ps.executeUpdate();
                }

                // Registrar los nuevos detalles.
                try (PreparedStatement ps = cn.prepareStatement(
                        sqlDetalle)) {

                    for (DetallePedido detalle : pedido.getDetalles()) {

                        ps.setInt(1, pedido.getIdPedido());

                        ps.setInt(
                                2,
                                detalle.getProducto().getIdProducto()
                        );

                        ps.setInt(
                                3,
                                detalle.getCantidad()
                        );

                        ps.setBigDecimal(
                                4,
                                detalle.getPrecioUnitario()
                        );

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                cn.commit();

                return true;

            } catch (SQLException | RuntimeException ex) {

                rollback(cn, ex);

                throw ex;
            }

        } catch (SQLException ex) {

            throw new RuntimeException(
                    "Error al actualizar el pedido.",
                    ex
            );
        }
    }

    @Override
    public List<HistorialEstadoPedido> listarHistorialEstados(int idPedido) {

        String sql
                = "SELECT "
                + "h.IdHistorial, "
                + "h.IdPedido, "
                + "e.IdEstado, "
                + "e.Codigo, "
                + "e.Nombre, "
                + "h.FechaCambio, "
                + "h.Observacion "
                + "FROM HistorialEstadoPedido h "
                + "INNER JOIN EstadoPedido e "
                + "ON h.IdEstado = e.IdEstado "
                + "WHERE h.IdPedido = ? "
                + "ORDER BY h.FechaCambio ASC";

        List<HistorialEstadoPedido> historial = new ArrayList<>();

        try (Connection cn = Conexion.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    EstadoPedido estado = new EstadoPedido();
                    estado.setIdEstado(rs.getInt("IdEstado"));
                    estado.setCodigo(rs.getString("Codigo"));
                    estado.setNombre(rs.getString("Nombre"));

                    HistorialEstadoPedido registro
                            = new HistorialEstadoPedido();

                    registro.setIdHistorial(rs.getInt("IdHistorial"));
                    registro.setIdPedido(rs.getInt("IdPedido"));
                    registro.setEstado(estado);

                    Timestamp fecha = rs.getTimestamp("FechaCambio");

                    if (fecha != null) {
                        registro.setFecha(fecha.toLocalDateTime());
                    }

                    registro.setObservacion(rs.getString("Observacion"));

                    historial.add(registro);
                }
            }

            return historial;

        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Error al consultar el historial del pedido.",
                    ex
            );
        }
    }

}
