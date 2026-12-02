package logica;

import dao.IClienteDAO;
import dao.IEstadoPedidoDAO;
import dao.IModalidadEntregaDAO;
import dao.IPedidoDAO;
import dao.IProductoDAO;
import entidad.AccionPedido;
import entidad.Cliente;
import entidad.DetallePedido;
import entidad.EstadoPedido;
import entidad.HistorialEstadoPedido;
import entidad.IEstadoPedido;
import entidad.ModalidadEntrega;
import entidad.Pedido;
import entidad.Producto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import logica.patrones.state.EstadoRegistrado;
import logica.patrones.strategy.*;

public class ServicioPedido {

    private final IPedidoDAO pedidoDAO;
    private final IEstadoPedidoDAO estadoDAO;
    private final IModalidadEntregaDAO modalidadDAO;
    private final IClienteDAO clienteDAO;
    private final IProductoDAO productoDAO;
    private final ModalidadEntregaFactory modalidadFactory;

    public ServicioPedido(
            IPedidoDAO pedidoDAO,
            IEstadoPedidoDAO estadoDAO,
            IModalidadEntregaDAO modalidadDAO,
            IClienteDAO clienteDAO,
            IProductoDAO productoDAO) {

        this(
                pedidoDAO,
                estadoDAO,
                modalidadDAO,
                clienteDAO,
                productoDAO,
                new ModalidadEntregaFactory()
        );
    }

    public ServicioPedido(
            IPedidoDAO pedidoDAO,
            IEstadoPedidoDAO estadoDAO,
            IModalidadEntregaDAO modalidadDAO,
            IClienteDAO clienteDAO,
            IProductoDAO productoDAO,
            ModalidadEntregaFactory modalidadFactory) {

        if (pedidoDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de pedidos es obligatorio."
            );
        }

        if (estadoDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de estados es obligatorio."
            );
        }

        if (modalidadDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de modalidades es obligatorio."
            );
        }

        if (clienteDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de clientes es obligatorio."
            );
        }

        if (productoDAO == null) {
            throw new IllegalArgumentException(
                    "El DAO de productos es obligatorio."
            );
        }

        if (modalidadFactory == null) {
            throw new IllegalArgumentException(
                    "La fábrica de modalidades es obligatoria."
            );
        }

        this.pedidoDAO = pedidoDAO;
        this.estadoDAO = estadoDAO;
        this.modalidadDAO = modalidadDAO;
        this.clienteDAO = clienteDAO;
        this.productoDAO = productoDAO;
        this.modalidadFactory = modalidadFactory;
    }

    public boolean registrarPedido(Pedido pedido) {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido es obligatorio."
            );
        }

        if (pedido.getCliente() == null
                || pedido.getCliente().getIdCliente() <= 0) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un cliente válido."
            );
        }

        if (pedido.getModalidad() == null
                || pedido.getModalidad().getIdModalidad() <= 0) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una modalidad de entrega."
            );
        }

        if (pedido.getDetalles() == null
                || pedido.getDetalles().isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido debe contener al menos un producto."
            );
        }

        try {

            // Comprobar que el cliente exista.
            Cliente clienteBD = clienteDAO.consultarPorId(
                    pedido.getCliente().getIdCliente()
            );

            if (clienteBD == null) {
                throw new IllegalArgumentException(
                        "El cliente seleccionado no existe."
                );
            }

            // Recuperar la modalidad vigente desde SQL Server.
            ModalidadEntrega modalidad = modalidadDAO.consultarPorId(
                    pedido.getModalidad().getIdModalidad()
            );

            if (modalidad == null) {
                throw new IllegalArgumentException(
                        "La modalidad seleccionada no existe."
                );
            }

            // Seleccionar la estrategia correspondiente.
            IModalidadEntrega estrategia
                    = modalidadFactory.crear(modalidad);

            // Validar las condiciones de entrega.
            if (!estrategia.validarCondicionesEntrega(modalidad)) {
                throw new IllegalArgumentException(
                        "La configuración de la modalidad "
                        + "de entrega no es válida."
                );
            }

            // Calcular costo y tiempo mediante Strategy.
            BigDecimal costoEntrega
                    = estrategia.calcularCosto(modalidad);

            int tiempoEstimado
                    = estrategia.calcularTiempoEstimado(modalidad);

            if (costoEntrega == null
                    || costoEntrega.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "El costo de entrega no es válido."
                );
            }

            if (tiempoEstimado <= 0) {
                throw new IllegalArgumentException(
                        "El tiempo estimado no es válido."
                );
            }

            pedido.setCliente(clienteBD);
            pedido.setModalidad(modalidad);
            pedido.setCostoEntrega(costoEntrega);
            pedido.setTiempoEstimadoMinutos(tiempoEstimado);

            // Validar productos y calcular subtotales.
            for (DetallePedido detalle : pedido.getDetalles()) {

                if (detalle == null) {
                    throw new IllegalArgumentException(
                            "El pedido contiene un detalle inválido."
                    );
                }

                if (detalle.getProducto() == null
                        || detalle.getProducto().getIdProducto() <= 0) {
                    throw new IllegalArgumentException(
                            "Cada detalle debe tener un producto válido."
                    );
                }

                Producto productoBD = productoDAO.consultarPorId(
                        detalle.getProducto().getIdProducto()
                );

                if (productoBD == null) {
                    throw new IllegalArgumentException(
                            "Uno de los productos seleccionados no existe."
                    );
                }

                if (!productoBD.isActivo()) {
                    throw new IllegalArgumentException(
                            "El producto "
                            + productoBD.getNombre()
                            + " está inactivo."
                    );
                }

                detalle.setProducto(productoBD);
                detalle.calcularSubtotal();
            }

            // Establecer fecha y estado inicial.
            if (pedido.getFecha() == null) {
                pedido.setFecha(LocalDateTime.now());
            }

            pedido.setEstado(new EstadoRegistrado());

            return pedidoDAO.registrar(pedido);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Error al validar los datos del pedido.", e
            );
        }
    }

    public boolean actualizarPedido(Pedido pedido) {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido es obligatorio."
            );
        }

        if (pedido.getIdPedido() <= 0) {
            throw new IllegalArgumentException(
                    "El ID del pedido no es válido."
            );
        }

        if (pedido.getCliente() == null
                || pedido.getCliente().getIdCliente() <= 0) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un cliente válido."
            );
        }

        if (pedido.getModalidad() == null
                || pedido.getModalidad().getIdModalidad() <= 0) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una modalidad de entrega."
            );
        }

        if (pedido.getDetalles() == null
                || pedido.getDetalles().isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido debe contener al menos un producto."
            );
        }

        try {

            // Consultar el pedido actual para validar su estado.
            Pedido pedidoActual = pedidoDAO.consultar(
                    pedido.getIdPedido()
            );

            if (pedidoActual == null) {
                throw new IllegalArgumentException(
                        "El pedido no existe."
                );
            }

            if (pedidoActual.getEstado() == null
                    || !"REGISTRADO".equals(
                            pedidoActual.getEstado().getCodigo())) {
                throw new IllegalStateException(
                        "Solo se pueden editar pedidos registrados."
                );
            }

            // Validar que el cliente exista.
            Cliente clienteBD = clienteDAO.consultarPorId(
                    pedido.getCliente().getIdCliente()
            );

            if (clienteBD == null) {
                throw new IllegalArgumentException(
                        "El cliente seleccionado no existe."
                );
            }

            // Recuperar la modalidad desde la base de datos.
            ModalidadEntrega modalidad = modalidadDAO.consultarPorId(
                    pedido.getModalidad().getIdModalidad()
            );

            if (modalidad == null) {
                throw new IllegalArgumentException(
                        "La modalidad seleccionada no existe."
                );
            }

            // Obtener la estrategia de entrega.
            IModalidadEntrega estrategia
                    = modalidadFactory.crear(modalidad);

            if (!estrategia.validarCondicionesEntrega(modalidad)) {
                throw new IllegalArgumentException(
                        "La configuración de la modalidad "
                        + "de entrega no es válida."
                );
            }

            // Calcular nuevamente el costo y tiempo.
            BigDecimal costoEntrega
                    = estrategia.calcularCosto(modalidad);

            int tiempoEstimado
                    = estrategia.calcularTiempoEstimado(modalidad);

            if (costoEntrega == null
                    || costoEntrega.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "El costo de entrega no es válido."
                );
            }

            if (tiempoEstimado <= 0) {
                throw new IllegalArgumentException(
                        "El tiempo estimado no es válido."
                );
            }

            pedido.setCliente(clienteBD);
            pedido.setModalidad(modalidad);
            pedido.setCostoEntrega(costoEntrega);
            pedido.setTiempoEstimadoMinutos(tiempoEstimado);

            // Validar los productos y recalcular subtotales.
            for (DetallePedido detalle : pedido.getDetalles()) {

                if (detalle == null) {
                    throw new IllegalArgumentException(
                            "El pedido contiene un detalle inválido."
                    );
                }

                if (detalle.getProducto() == null
                        || detalle.getProducto().getIdProducto() <= 0) {
                    throw new IllegalArgumentException(
                            "Cada detalle debe tener un producto válido."
                    );
                }

                if (detalle.getCantidad() <= 0) {
                    throw new IllegalArgumentException(
                            "La cantidad de los productos debe ser mayor a cero."
                    );
                }

                Producto productoBD = productoDAO.consultarPorId(
                        detalle.getProducto().getIdProducto()
                );

                if (productoBD == null) {
                    throw new IllegalArgumentException(
                            "Uno de los productos seleccionados no existe."
                    );
                }

                if (!productoBD.isActivo()) {
                    throw new IllegalArgumentException(
                            "El producto "
                            + productoBD.getNombre()
                            + " está inactivo."
                    );
                }

                detalle.setProducto(productoBD);
                detalle.calcularSubtotal();
            }

            // Conservar el estado original del pedido.
            pedido.setEstado(pedidoActual.getEstado());

            return pedidoDAO.actualizar(pedido);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Error al actualizar los datos del pedido.", e
            );
        }
    }

    public Pedido consultarPedido(int idPedido) {

        if (idPedido <= 0) {
            throw new IllegalArgumentException(
                    "El ID del pedido debe ser válido."
            );
        }

        return pedidoDAO.consultar(idPedido);
    }

    public boolean actualizarEstado(
            int idPedido, AccionPedido accion) {

        if (idPedido <= 0) {
            throw new IllegalArgumentException(
                    "El ID del pedido debe ser válido."
            );
        }

        if (accion == null) {
            throw new IllegalArgumentException(
                    "La acción es obligatoria."
            );
        }

        Pedido pedido = pedidoDAO.consultar(idPedido);

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no existe."
            );
        }

        if (pedido.getEstado() == null) {
            throw new IllegalStateException(
                    "El pedido no tiene un estado asignado."
            );
        }

        // State determina si la transición está permitida.
        IEstadoPedido nuevoEstado
                = pedido.getEstado().cambiarEstado(accion);

        // Recuperar el estado equivalente de la base de datos.
        EstadoPedido estadoBD = estadoDAO.consultarPorCodigo(
                nuevoEstado.getCodigo()
        );

        if (estadoBD == null) {
            throw new IllegalStateException(
                    "No existe en la base de datos el estado: "
                    + nuevoEstado.getCodigo()
            );
        }

        boolean actualizado = pedidoDAO.actualizarEstado(
                idPedido, estadoBD
        );

        if (actualizado) {
            pedido.setEstado(nuevoEstado);
        }

        return actualizado;
    }

    public List<AccionPedido> listarAccionesDisponibles(
            int idPedido) {

        Pedido pedido = consultarPedido(idPedido);

        if (pedido == null || pedido.getEstado() == null) {
            return new ArrayList<>();
        }

        return pedido.obtenerAccionesDisponibles();
    }

    public List<EstadoPedido> listarEstados() {
        return estadoDAO.listarActivos();
    }

    public List<ModalidadEntrega> listarModalidades() {
        return modalidadDAO.listarActivas();
    }

    public List<Pedido> listarPedidos() {
        return pedidoDAO.listar();
    }

    public List<Cliente> listarClientes() {
        try {
            return clienteDAO.listar();
        } catch (java.sql.SQLException ex) {
            throw new RuntimeException("Error al listar los clientes.", ex);
        }
    }

    public List<Producto> listarProductos() {
        try {
            return productoDAO.listar();
        } catch (java.sql.SQLException ex) {
            throw new RuntimeException("Error al listar los productos.", ex);
        }
    }

    public List<HistorialEstadoPedido> listarHistorialEstados(
            int idPedido) {

        if (idPedido <= 0) {
            throw new IllegalArgumentException(
                    "El ID del pedido debe ser válido."
            );
        }

        return pedidoDAO.listarHistorialEstados(idPedido);
    }
}
