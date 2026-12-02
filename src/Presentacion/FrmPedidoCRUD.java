package Presentacion;

import entidad.Cliente;
import entidad.DetallePedido;
import entidad.ModalidadEntrega;
import entidad.Pedido;
import entidad.Producto;
import java.awt.Component;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JDesktopPane;
import javax.swing.JList;
import javax.swing.table.DefaultTableModel;
import logica.ServicioPedido;
import util.UtilidadUI;

public class FrmPedidoCRUD extends javax.swing.JInternalFrame {

    private final ServicioPedido servicio;
    private final FrmPedidoLista ventanaLista;
    private final Pedido pedidoEditar;

    private List<Producto> productos;
    private DefaultTableModel modeloProductos;
    private DefaultTableModel modeloDetalles;

    private final List<DetallePedido> detalles = new ArrayList<>();

    public FrmPedidoCRUD(ServicioPedido servicio,
            FrmPedidoLista ventanaLista,
            Pedido pedido) {
        initComponents();
        this.servicio = servicio;
        this.ventanaLista = ventanaLista;
        this.pedidoEditar = pedido;

        configurarFormulario();
        configurarRenderersCombos();
        cargarClientes();
        cargarProductos();
        cargarModalidades();

        if (pedidoEditar != null) {
            setTitle("Editar pedido");
            btnRegistrar.setText("ACTUALIZAR");
            cargarDatos();
        } else {
            setTitle("Registrar pedido");
        }
    }

    private void configurarRenderersCombos() {

        cboCliente.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof Cliente cliente) {
                    setText(cliente.getNombres() + " " + cliente.getApellidos());
                }

                return this;
            }
        });

        cboModalidad.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof ModalidadEntrega modalidad) {
                    setText(modalidad.getNombre());
                }

                return this;
            }
        });
    }

    private void cargarDatos() {

        txtIdPedido.setText(
                String.valueOf(pedidoEditar.getIdPedido())
        );

        // Seleccionar cliente por su ID.
        for (int i = 0; i < cboCliente.getItemCount(); i++) {

            Cliente cliente = cboCliente.getItemAt(i);

            if (cliente.getIdCliente()
                    == pedidoEditar.getCliente().getIdCliente()) {

                cboCliente.setSelectedIndex(i);
                break;
            }
        }

        // Seleccionar modalidad por su ID.
        for (int i = 0; i < cboModalidad.getItemCount(); i++) {

            ModalidadEntrega modalidad = cboModalidad.getItemAt(i);

            if (modalidad.getIdModalidad()
                    == pedidoEditar.getModalidad().getIdModalidad()) {

                cboModalidad.setSelectedIndex(i);
                break;
            }
        }

        detalles.clear();
        modeloDetalles.setRowCount(0);

        for (DetallePedido detalle : pedidoEditar.getDetalles()) {

            detalles.add(detalle);

            modeloDetalles.addRow(new Object[]{
                detalle.getProducto().getIdProducto(),
                detalle.getProducto().getNombre(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal()
            });
        }

        actualizarTotales();
    }

    private void configurarFormulario() {
        setTitle("Registrar venta");
        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);

        modeloProductos = new DefaultTableModel(
                new Object[]{"ID", "Producto", "Precio"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        modeloDetalles = new DefaultTableModel(
                new Object[]{"ID", "Producto", "Cantidad",
                    "Precio unitario", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tblProductos.setModel(modeloProductos);
        tblDetalles.setModel(modeloDetalles);

        tblProductos.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);

        tblDetalles.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);

        spnCantidad.setValue(1);

        txtSubtotal.setEditable(false);
        txtCostoEntrega.setEditable(false);
        txtTotal.setEditable(false);

        txtSubtotal.setText("0.00");
        txtCostoEntrega.setText("0.00");
        txtTotal.setText("0.00");
    }

    private void cargarClientes() {
        try {
            cboCliente.removeAllItems();

            for (Cliente cliente : servicio.listarClientes()) {
                cboCliente.addItem(cliente);
            }

        } catch (Exception ex) {
            UtilidadUI.mostrarError(
                    this, "Error al cargar los clientes.", ex);
        }
    }

    private void cargarProductos() {
        try {
            productos = servicio.listarProductos();
            modeloProductos.setRowCount(0);

            for (Producto producto : productos) {
                if (producto.isActivo()) {
                    modeloProductos.addRow(new Object[]{
                        producto.getIdProducto(),
                        producto.getNombre(),
                        producto.getPrecio()
                    });
                }
            }

        } catch (Exception ex) {
            UtilidadUI.mostrarError(
                    this, "Error al cargar los productos.", ex);
        }
    }

    private void actualizarPedido() {

        Cliente cliente = (Cliente) cboCliente.getSelectedItem();

        ModalidadEntrega modalidad
                = (ModalidadEntrega) cboModalidad.getSelectedItem();

        if (cliente == null) {
            UtilidadUI.mostrarAdvertencia(
                    this, "Seleccione un cliente.");
            return;
        }

        if (modalidad == null) {
            UtilidadUI.mostrarAdvertencia(
                    this, "Seleccione una modalidad de entrega.");
            return;
        }

        if (detalles.isEmpty()) {
            UtilidadUI.mostrarAdvertencia(
                    this, "Agregue al menos un producto.");
            return;
        }

        if (!UtilidadUI.confirmar(
                this, "¿Está seguro de actualizar este pedido?")) {
            return;
        }

        try {

            pedidoEditar.setCliente(cliente);
            pedidoEditar.setModalidad(modalidad);
            pedidoEditar.setDetalles(new ArrayList<>(detalles));

            boolean actualizado = servicio.actualizarPedido(pedidoEditar);

            if (actualizado) {

                UtilidadUI.mostrarInformacion(
                        this, "Pedido actualizado correctamente.");

                ventanaLista.cargarPedidos();
                dispose();

            } else {

                UtilidadUI.mostrarAdvertencia(
                        this,
                        "No se pudo actualizar el pedido. "
                        + "Verifique que continúe en estado REGISTRADO.");
            }

        } catch (Exception ex) {

            UtilidadUI.mostrarError(
                    this, "Error al actualizar el pedido.", ex);
        }
    }

    private void cargarModalidades() {
        try {
            cboModalidad.removeAllItems();

            for (ModalidadEntrega modalidad : servicio.listarModalidades()) {
                if (modalidad.isActivo()) {
                    cboModalidad.addItem(modalidad);
                }
            }

        } catch (Exception ex) {
            UtilidadUI.mostrarError(
                    this, "Error al cargar las modalidades.", ex);
        }
    }

    private void agregarProducto() {
        int fila = tblProductos.getSelectedRow();

        if (fila == -1) {
            UtilidadUI.mostrarAdvertencia(
                    this, "Seleccione un producto del catálogo.");
            return;
        }

        int idProducto = (int) modeloProductos.getValueAt(fila, 0);
        int cantidad = (int) spnCantidad.getValue();

        if (cantidad <= 0) {
            UtilidadUI.mostrarAdvertencia(
                    this, "La cantidad debe ser mayor que cero.");
            return;
        }

        Producto productoSeleccionado = null;

        for (Producto producto : productos) {
            if (producto.getIdProducto() == idProducto) {
                productoSeleccionado = producto;
                break;
            }
        }

        if (productoSeleccionado == null) {
            UtilidadUI.mostrarAdvertencia(
                    this, "No se encontró el producto seleccionado.");
            return;
        }

        for (DetallePedido detalle : detalles) {
            if (detalle.getProducto().getIdProducto() == idProducto) {
                UtilidadUI.mostrarAdvertencia(
                        this, "El producto ya está agregado al detalle.");
                return;
            }
        }

        DetallePedido detalle = new DetallePedido();
        detalle.setProducto(productoSeleccionado);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(productoSeleccionado.getPrecio());

        BigDecimal subtotal = detalle.getPrecioUnitario()
                .multiply(BigDecimal.valueOf(cantidad));

        detalle.setSubtotal(subtotal);

        detalles.add(detalle);

        modeloDetalles.addRow(new Object[]{
            productoSeleccionado.getIdProducto(),
            productoSeleccionado.getNombre(),
            cantidad,
            detalle.getPrecioUnitario(),
            subtotal
        });

        actualizarTotales();
    }

    private void quitarProducto() {
        int fila = tblDetalles.getSelectedRow();

        if (fila == -1) {
            UtilidadUI.mostrarAdvertencia(
                    this, "Seleccione un producto del detalle.");
            return;
        }

        detalles.remove(fila);
        modeloDetalles.removeRow(fila);

        actualizarTotales();
    }

    private void actualizarTotales() {
        BigDecimal subtotal = BigDecimal.ZERO;

        for (DetallePedido detalle : detalles) {
            subtotal = subtotal.add(detalle.getSubtotal());
        }

        BigDecimal costoEntrega = BigDecimal.ZERO;

        ModalidadEntrega modalidad
                = (ModalidadEntrega) cboModalidad.getSelectedItem();

        if (modalidad != null) {
            costoEntrega = modalidad.getCosto();
        }

        BigDecimal total = subtotal.add(costoEntrega);

        txtSubtotal.setText(subtotal.toPlainString());
        txtCostoEntrega.setText(costoEntrega.toPlainString());
        txtTotal.setText(total.toPlainString());
    }

    private void guardarPedido() {

        if (pedidoEditar == null) {
            registrarPedido();
        } else {
            actualizarPedido();
        }
    }

    private void registrarPedido() {
        Cliente cliente = (Cliente) cboCliente.getSelectedItem();

        ModalidadEntrega modalidad
                = (ModalidadEntrega) cboModalidad.getSelectedItem();

        if (cliente == null) {
            UtilidadUI.mostrarAdvertencia(
                    this, "Seleccione un cliente.");
            return;
        }

        if (modalidad == null) {
            UtilidadUI.mostrarAdvertencia(
                    this, "Seleccione una modalidad de entrega.");
            return;
        }

        if (detalles.isEmpty()) {
            UtilidadUI.mostrarAdvertencia(
                    this, "Agregue al menos un producto.");
            return;
        }

        Pedido pedido = new Pedido();

        pedido.setCliente(cliente);
        pedido.setModalidad(modalidad);
        pedido.setDetalles(new ArrayList<>(detalles));

        if (!UtilidadUI.confirmar(
                this, "¿Está seguro de registrar esta venta?")) {
            return;
        }

        try {

            boolean registrado = servicio.registrarPedido(pedido);

            if (registrado) {

                UtilidadUI.mostrarInformacion(
                        this, "Venta registrada correctamente.");

                ventanaLista.cargarPedidos();
                dispose();

            } else {

                UtilidadUI.mostrarAdvertencia(
                        this, "No se pudo registrar la venta.");
            }

        } catch (Exception ex) {

            UtilidadUI.mostrarError(
                    this, "Error al registrar la venta.", ex);
        }
    }

    private void limpiarFormulario() {
        detalles.clear();
        modeloDetalles.setRowCount(0);

        spnCantidad.setValue(1);

        if (cboCliente.getItemCount() > 0) {
            cboCliente.setSelectedIndex(0);
        }

        if (cboModalidad.getItemCount() > 0) {
            cboModalidad.setSelectedIndex(0);
        }

        actualizarTotales();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        txtIdPedido = new javax.swing.JTextField();
        btnRegistrar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        cboCliente = new javax.swing.JComboBox<>();
        cboModalidad = new javax.swing.JComboBox<>();
        txtBuscar = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblProductos = new javax.swing.JTable();
        jLabel18 = new javax.swing.JLabel();
        btnQuitar = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDetalles = new javax.swing.JTable();
        jLabel19 = new javax.swing.JLabel();
        txtSubtotal = new javax.swing.JTextField();
        jLabel22 = new javax.swing.JLabel();
        txtCostoEntrega = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        txtTotal = new javax.swing.JTextField();
        txtProducto = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();
        btnLimpiar = new javax.swing.JButton();
        btnAgregar = new javax.swing.JButton();
        jLabel21 = new javax.swing.JLabel();
        spnCantidad = new javax.swing.JSpinner();
        btnBuscar2 = new javax.swing.JButton();

        setTitle("Pedido - CRUD");

        jPanel3.setBackground(new java.awt.Color(33, 36, 45));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel12.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("ID:");
        jPanel3.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 33, -1, -1));

        txtIdPedido.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        txtIdPedido.setEnabled(false);
        jPanel3.add(txtIdPedido, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 20, 110, 30));

        btnRegistrar.setBackground(new java.awt.Color(62, 66, 75));
        btnRegistrar.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnRegistrar.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrar.setText("REGISTRAR");
        btnRegistrar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);
        jPanel3.add(btnRegistrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(185, 670, 111, 33));

        btnCerrar.setBackground(new java.awt.Color(62, 66, 75));
        btnCerrar.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnCerrar.setForeground(new java.awt.Color(255, 255, 255));
        btnCerrar.setText("CERRAR");
        btnCerrar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);
        jPanel3.add(btnCerrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(302, 670, 103, 33));

        jLabel16.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(255, 255, 255));
        jLabel16.setText("Modalidad:");
        jPanel3.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(325, 69, 70, -1));

        jLabel17.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(255, 255, 255));
        jLabel17.setText("Cliente:");
        jPanel3.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 69, 43, -1));

        jPanel3.add(cboCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 62, 247, -1));

        cboModalidad.addActionListener(this::cboModalidadActionPerformed);
        jPanel3.add(cboModalidad, new org.netbeans.lib.awtextra.AbsoluteConstraints(406, 62, 260, -1));
        jPanel3.add(txtBuscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 100, 305, -1));

        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tblProductos);

        jPanel3.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 150, 730, 170));

        jLabel18.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(255, 255, 255));
        jLabel18.setText("Buscar");
        jPanel3.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 100, 38, -1));

        btnQuitar.setBackground(new java.awt.Color(62, 66, 75));
        btnQuitar.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnQuitar.setForeground(new java.awt.Color(255, 255, 255));
        btnQuitar.setText("Quitar");
        btnQuitar.setAlignmentY(0.0F);
        btnQuitar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnQuitar.addActionListener(this::btnQuitarActionPerformed);
        jPanel3.add(btnQuitar, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 330, 90, -1));

        jPanel4.setBackground(new java.awt.Color(33, 36, 45));
        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Detalles", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 12), new java.awt.Color(255, 255, 255))); // NOI18N
        jPanel4.setForeground(new java.awt.Color(255, 255, 255));
        jPanel4.setToolTipText("");

        tblDetalles.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblDetalles);

        jLabel19.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(255, 255, 255));
        jLabel19.setText("Subtotal:");

        jLabel22.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(255, 255, 255));
        jLabel22.setText("Delivery:");

        jLabel23.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(255, 255, 255));
        jLabel23.setText("Total:");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtSubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCostoEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(130, Short.MAX_VALUE))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jScrollPane1)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCostoEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        jPanel3.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 390, -1, -1));
        jPanel3.add(txtProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 330, 305, -1));

        jLabel20.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(255, 255, 255));
        jLabel20.setText("Cantidad:");
        jPanel3.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 330, 60, 30));

        btnLimpiar.setBackground(new java.awt.Color(62, 66, 75));
        btnLimpiar.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnLimpiar.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setAlignmentY(0.0F);
        btnLimpiar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        jPanel3.add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 100, 90, -1));

        btnAgregar.setBackground(new java.awt.Color(62, 66, 75));
        btnAgregar.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnAgregar.setForeground(new java.awt.Color(255, 255, 255));
        btnAgregar.setText("Agregar");
        btnAgregar.setAlignmentY(0.0F);
        btnAgregar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnAgregar.addActionListener(this::btnAgregarActionPerformed);
        jPanel3.add(btnAgregar, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 330, 90, -1));

        jLabel21.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(255, 255, 255));
        jLabel21.setText("Producto:");
        jPanel3.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 330, 60, 30));
        jPanel3.add(spnCantidad, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 330, 80, -1));

        btnBuscar2.setBackground(new java.awt.Color(62, 66, 75));
        btnBuscar2.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnBuscar2.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscar2.setText("BUSCAR");
        btnBuscar2.setAlignmentY(0.0F);
        btnBuscar2.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnBuscar2.addActionListener(this::btnBuscar2ActionPerformed);
        jPanel3.add(btnBuscar2, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 100, 90, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 755, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 736, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        guardarPedido();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnQuitarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarActionPerformed
        quitarProducto();
    }//GEN-LAST:event_btnQuitarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarFormulario();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        agregarProducto();
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnBuscar2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscar2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnBuscar2ActionPerformed

    private void cboModalidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboModalidadActionPerformed
        actualizarTotales();
    }//GEN-LAST:event_cboModalidadActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnBuscar2;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnGuardar1;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnQuitar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<Cliente> cboCliente;
    private javax.swing.JComboBox<ModalidadEntrega> cboModalidad;
    private javax.swing.JCheckBox chkActivo;
    private javax.swing.JCheckBox chkActivo1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSpinner spnCantidad;
    private javax.swing.JTable tblDetalles;
    private javax.swing.JTable tblProductos;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtCostoEntrega;
    private javax.swing.JTextField txtDescripcion;
    private javax.swing.JTextField txtDescripcion1;
    private javax.swing.JTextField txtIdPedido;
    private javax.swing.JTextField txtIdProducto;
    private javax.swing.JTextField txtIdProducto1;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtNombre1;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtPrecio1;
    private javax.swing.JTextField txtProducto;
    private javax.swing.JTextField txtSubtotal;
    private javax.swing.JTextField txtTotal;
    // End of variables declaration//GEN-END:variables
}
