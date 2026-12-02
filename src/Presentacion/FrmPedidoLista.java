package Presentacion;

import entidad.AccionPedido;
import entidad.DetallePedido;
import entidad.HistorialEstadoPedido;
import entidad.Pedido;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JDesktopPane;
import javax.swing.table.DefaultTableModel;
import logica.ServicioPedido;
import util.UtilidadUI;

public class FrmPedidoLista extends javax.swing.JInternalFrame {

    private final ServicioPedido servicio;
    private final JDesktopPane escritorio;

    private DefaultTableModel modelo;

    private final DateTimeFormatter formatoFecha
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public FrmPedidoLista(ServicioPedido servicio, JDesktopPane escritorio) {
        initComponents();
        this.servicio = servicio;
        this.escritorio = escritorio;

        configurarTabla();
        cargarPedidos();
    }

    private void configurarTabla() {

        modelo = new DefaultTableModel(
                new Object[]{
                    "ID",
                    "Fecha",
                    "Cliente",
                    "Estado",
                    "Modalidad",
                    "Costo entrega",
                    "Tiempo estimado"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tblPedidos.setModel(modelo);
        tblPedidos.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    public void cargarPedidos() {

        try {
            modelo.setRowCount(0);

            List<Pedido> pedidos = servicio.listarPedidos();

            for (Pedido pedido : pedidos) {
                agregarFila(pedido);
            }

        } catch (Exception ex) {
            UtilidadUI.mostrarError(
                    this,
                    "No se pudieron cargar las ventas.",
                    ex
            );
        }
    }

    private void agregarFila(Pedido pedido) {

        modelo.addRow(new Object[]{
            pedido.getIdPedido(),
            pedido.getFecha().format(formatoFecha),
            pedido.getCliente().getNombres() + " "
            + pedido.getCliente().getApellidos(),
            pedido.getEstado().getCodigo(),
            pedido.getModalidad().getNombre(),
            pedido.getCostoEntrega(),
            pedido.getTiempoEstimadoMinutos() + " min"
        });
    }

    private Pedido obtenerSeleccionado() {

        int fila = tblPedidos.getSelectedRow();

        if (fila == -1) {
            UtilidadUI.mostrarAdvertencia(
                    this,
                    "Seleccione una venta."
            );
            return null;
        }

        int filaModelo = tblPedidos.convertRowIndexToModel(fila);
        int idPedido = Integer.parseInt(
                modelo.getValueAt(filaModelo, 0).toString()
        );

        try {
            Pedido pedido = servicio.consultarPedido(idPedido);

            if (pedido == null) {
                UtilidadUI.mostrarAdvertencia(
                        this,
                        "No se encontró la venta seleccionada."
                );
            }

            return pedido;

        } catch (Exception ex) {
            UtilidadUI.mostrarError(
                    this,
                    "No se pudo consultar la venta.",
                    ex
            );
            return null;
        }
    }

    private void buscarPedido() {

        String texto = txtBuscar.getText().trim();

        if (texto.isEmpty()) {
            UtilidadUI.mostrarAdvertencia(
                    this,
                    "Ingrese el código de la venta."
            );
            return;
        }

        try {
            int idPedido = Integer.parseInt(texto);

            if (idPedido <= 0) {
                UtilidadUI.mostrarAdvertencia(
                        this,
                        "Ingrese un código válido."
                );
                return;
            }

            Pedido pedido = servicio.consultarPedido(idPedido);

            modelo.setRowCount(0);

            if (pedido == null) {
                UtilidadUI.mostrarInformacion(
                        this,
                        "No se encontró la venta."
                );
                return;
            }

            agregarFila(pedido);

        } catch (NumberFormatException ex) {
            UtilidadUI.mostrarAdvertencia(
                    this,
                    "El código debe ser numérico."
            );

        } catch (Exception ex) {
            UtilidadUI.mostrarError(
                    this,
                    "Error al buscar la venta.",
                    ex
            );
        }
    }

    private void verDetallePedido() {

        Pedido pedido = obtenerSeleccionado();

        if (pedido == null) {
            return;
        }

        StringBuilder detalle = new StringBuilder();

        detalle.append("VENTA N.° ")
                .append(pedido.getIdPedido())
                .append("\n\n");

        detalle.append("Cliente: ")
                .append(pedido.getCliente().getNombres())
                .append(" ")
                .append(pedido.getCliente().getApellidos())
                .append("\n");

        detalle.append("Fecha: ")
                .append(pedido.getFecha().format(formatoFecha))
                .append("\n");

        detalle.append("Estado: ")
                .append(pedido.getEstado().getCodigo())
                .append("\n");

        detalle.append("Modalidad: ")
                .append(pedido.getModalidad().getNombre())
                .append("\n\n");

        detalle.append("PRODUCTOS\n");

        BigDecimal subtotal = BigDecimal.ZERO;

        for (DetallePedido item : pedido.getDetalles()) {

            detalle.append("--------------------------------\n");

            detalle.append("Producto: ")
                    .append(item.getProducto().getNombre())
                    .append("\n");

            detalle.append("Cantidad: ")
                    .append(item.getCantidad())
                    .append("\n");

            detalle.append("Precio unitario: S/ ")
                    .append(item.getPrecioUnitario())
                    .append("\n");

            detalle.append("Importe: S/ ")
                    .append(item.getSubtotal())
                    .append("\n");

            subtotal = subtotal.add(item.getSubtotal());
        }

        BigDecimal costoEntrega = pedido.getCostoEntrega();
        BigDecimal total = subtotal.add(costoEntrega);

        detalle.append("\nSubtotal: S/ ").append(subtotal);
        detalle.append("\nCosto de entrega: S/ ").append(costoEntrega);
        detalle.append("\nTOTAL: S/ ").append(total);

        UtilidadUI.mostrarInformacion(
                this,
                detalle.toString()
        );
    }

    private void cambiarEstadoPedido() {

        Pedido pedido = obtenerSeleccionado();

        if (pedido == null) {
            return;
        }

        try {
            List<AccionPedido> acciones
                    = servicio.listarAccionesDisponibles(
                            pedido.getIdPedido()
                    );

            if (acciones == null || acciones.isEmpty()) {
                UtilidadUI.mostrarInformacion(
                        this,
                        "La venta no tiene acciones disponibles."
                );
                return;
            }

            AccionPedido accion = UtilidadUI.seleccionarOpcion(
                    this,
                    "Seleccione la acción:",
                    "Cambiar estado",
                    acciones.toArray(new AccionPedido[0])
            );

            if (accion == null) {
                return;
            }

            if (!UtilidadUI.confirmar(
                    this,
                    "¿Desea ejecutar la acción " + accion + "?")) {
                return;
            }

            boolean resultado = servicio.actualizarEstado(
                    pedido.getIdPedido(),
                    accion
            );

            if (resultado) {
                UtilidadUI.mostrarInformacion(
                        this,
                        "Estado actualizado correctamente."
                );

                cargarPedidos();

            } else {
                UtilidadUI.mostrarAdvertencia(
                        this,
                        "No se pudo actualizar el estado."
                );
            }

        } catch (Exception ex) {
            UtilidadUI.mostrarError(
                    this,
                    "Error al actualizar el estado.",
                    ex
            );
        }
    }

    private void editarPedido() {

        Pedido pedido = obtenerSeleccionado();

        if (pedido == null) {
            return;
        }

        if (!"REGISTRADO".equals(
                pedido.getEstado().getCodigo())) {

            UtilidadUI.mostrarAdvertencia(
                    this,
                    "Solo se pueden editar pedidos registrados."
            );
            return;
        }

        FrmPedidoCRUD formulario
                = new FrmPedidoCRUD(servicio, this, pedido);

        formulario.setVisible(true);
        escritorio.add(formulario);
        formulario.toFront();
    }

    private void verHistorialPedido() {

        Pedido pedido = obtenerSeleccionado();

        if (pedido == null) {
            return;
        }

        try {

            List<HistorialEstadoPedido> registros
                    = servicio.listarHistorialEstados(
                            pedido.getIdPedido()
                    );

            StringBuilder historial = new StringBuilder();

            historial.append("HISTORIAL DE LA VENTA N.° ")
                    .append(pedido.getIdPedido())
                    .append("\n\n");

            if (registros == null || registros.isEmpty()) {

                historial.append(
                        "No existen registros en el historial."
                );

            } else {

                for (HistorialEstadoPedido registro : registros) {

                    historial.append("--------------------------------\n");

                    historial.append("Estado: ")
                            .append(registro.getEstado().getCodigo())
                            .append("\n");

                    historial.append("Fecha: ")
                            .append(registro.getFecha() != null
                                    ? registro.getFecha().format(formatoFecha)
                                    : "No disponible")
                            .append("\n");

                    historial.append("Observación: ")
                            .append(registro.getObservacion() != null
                                    ? registro.getObservacion()
                                    : "Sin observación")
                            .append("\n\n");
                }
            }

            UtilidadUI.mostrarInformacion(
                    this,
                    historial.toString()
            );

        } catch (Exception ex) {

            UtilidadUI.mostrarError(
                    this,
                    "No se pudo consultar el historial de la venta.",
                    ex
            );
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPedidos = new javax.swing.JTable();
        btnNuevo = new javax.swing.JButton();
        txtBuscar = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        btnBuscar = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnHistorial = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();
        btnTodos = new javax.swing.JButton();
        btnDetalle = new javax.swing.JButton();
        btnCambiarEstado = new javax.swing.JButton();

        setTitle("PEDIDOS");

        jPanel1.setBackground(new java.awt.Color(33, 36, 45));

        tblPedidos.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblPedidos);

        btnNuevo.setBackground(new java.awt.Color(62, 66, 75));
        btnNuevo.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnNuevo.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevo.setText("NUEVO");
        btnNuevo.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnNuevo.addActionListener(this::btnNuevoActionPerformed);

        txtBuscar.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N

        jLabel2.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Buscar:");

        btnBuscar.setBackground(new java.awt.Color(62, 66, 75));
        btnBuscar.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnBuscar.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscar.setText("BUSCAR");
        btnBuscar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnBuscar.addActionListener(this::btnBuscarActionPerformed);

        btnEditar.setBackground(new java.awt.Color(62, 66, 75));
        btnEditar.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnEditar.setForeground(new java.awt.Color(255, 255, 255));
        btnEditar.setText("EDITAR");
        btnEditar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnEditar.addActionListener(this::btnEditarActionPerformed);

        btnHistorial.setBackground(new java.awt.Color(62, 66, 75));
        btnHistorial.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnHistorial.setForeground(new java.awt.Color(255, 255, 255));
        btnHistorial.setText("HISTORIAL");
        btnHistorial.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnHistorial.addActionListener(this::btnHistorialActionPerformed);

        btnCerrar.setBackground(new java.awt.Color(62, 66, 75));
        btnCerrar.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnCerrar.setForeground(new java.awt.Color(255, 255, 255));
        btnCerrar.setText("CERRAR");
        btnCerrar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);

        btnTodos.setBackground(new java.awt.Color(62, 66, 75));
        btnTodos.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnTodos.setForeground(new java.awt.Color(255, 255, 255));
        btnTodos.setText("TODOS");
        btnTodos.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnTodos.addActionListener(this::btnTodosActionPerformed);

        btnDetalle.setBackground(new java.awt.Color(62, 66, 75));
        btnDetalle.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnDetalle.setForeground(new java.awt.Color(255, 255, 255));
        btnDetalle.setText("DETALLE");
        btnDetalle.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnDetalle.addActionListener(this::btnDetalleActionPerformed);

        btnCambiarEstado.setBackground(new java.awt.Color(62, 66, 75));
        btnCambiarEstado.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnCambiarEstado.setForeground(new java.awt.Color(255, 255, 255));
        btnCambiarEstado.setText("CAMBIAR ESTADO");
        btnCambiarEstado.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnCambiarEstado.addActionListener(this::btnCambiarEstadoActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 438, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnEditar, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnTodos, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnCambiarEstado)))
                        .addGap(0, 31, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(40, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEditar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTodos, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCambiarEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        FrmPedidoCRUD formulario
                = new FrmPedidoCRUD(servicio, this, null);

        formulario.setVisible(true);
        escritorio.add(formulario);
        formulario.toFront();
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        buscarPedido();
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        editarPedido();
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnHistorialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistorialActionPerformed
        verHistorialPedido();
    }//GEN-LAST:event_btnHistorialActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    private void btnTodosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTodosActionPerformed
        txtBuscar.setText("");
        cargarPedidos();
    }//GEN-LAST:event_btnTodosActionPerformed

    private void btnDetalleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDetalleActionPerformed
        verDetallePedido();
    }//GEN-LAST:event_btnDetalleActionPerformed

    private void btnCambiarEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCambiarEstadoActionPerformed
        cambiarEstadoPedido();

    }//GEN-LAST:event_btnCambiarEstadoActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnCambiarEstado;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnDetalle;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnHistorial;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JButton btnTodos;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblPedidos;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
