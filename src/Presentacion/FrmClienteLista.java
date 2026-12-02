package Presentacion;

import entidad.Cliente;
import java.util.List;
import javax.swing.JDesktopPane;
import javax.swing.table.DefaultTableModel;
import logica.ServicioCliente;
import util.UtilidadUI;


public class FrmClienteLista extends javax.swing.JInternalFrame {

    private final ServicioCliente servicio;
    private final JDesktopPane escritorio;
    private DefaultTableModel modelo;
    /**
     * Creates new form FrmClienteLista
     */
    public FrmClienteLista(ServicioCliente servicio,
            JDesktopPane escritorio) {
        
        this.servicio = servicio;
        this.escritorio = escritorio;

        initComponents();
        configurarTabla();
        listarClientes();
    }
    
    public void listarClientes() {

        try {
            List<Cliente> clientes = servicio.listar();
            cargarTabla(clientes);

        } catch (Exception ex) {
            UtilidadUI.mostrarError(
                    this,
                    "Error al listar los clientes.",
                    ex
            );
        }
    }

    private void buscarClientes() {

        String nombre = txtBuscar.getText().trim();

        if (nombre.isEmpty()) {
            listarClientes();
            return;
        }

        try {
            List<Cliente> clientes = servicio.buscarPorNombre(nombre);
            cargarTabla(clientes);

        } catch (Exception ex) {
            UtilidadUI.mostrarError(
                    this,
                    "Error al buscar los clientes.",
                    ex
            );
        }
    }

    private void cargarTabla(List<Cliente> clientes) {

        modelo.setRowCount(0);

        for (Cliente cliente : clientes) {

            modelo.addRow(new Object[]{
                cliente.getIdCliente(),
                cliente.getNombres(),
                cliente.getApellidos(),
                cliente.getTelefono(),
                cliente.getDireccion()
            });
        }
    }

    private void editarCliente() {

        int filaSeleccionada = tbl.getSelectedRow();

        if (filaSeleccionada == -1) {
            UtilidadUI.mostrarAdvertencia(
                    this,
                    "Seleccione un cliente para editar."
            );
            return;
        }

        int filaModelo = tbl.convertRowIndexToModel(filaSeleccionada);

        int idCliente = (int) modelo.getValueAt(filaModelo, 0);

        try {
            Cliente cliente = servicio.consultarPorId(idCliente);

            if (cliente == null) {
                UtilidadUI.mostrarAdvertencia(
                        this,
                        "No se encontró el cliente seleccionado."
                );
                listarClientes();
                return;
            }

            abrirFormulario(cliente);

        } catch (Exception ex) {
            UtilidadUI.mostrarError(
                    this,
                    "Error al consultar el cliente.",
                    ex
            );
        }
    }

    private void eliminarCliente() {

        int filaSeleccionada = tbl.getSelectedRow();

        if (filaSeleccionada == -1) {
            UtilidadUI.mostrarAdvertencia(
                    this,
                    "Seleccione un cliente para eliminar."
            );
            return;
        }

        int filaModelo = tbl.convertRowIndexToModel(filaSeleccionada);

        int idCliente = (int) modelo.getValueAt(filaModelo, 0);

        boolean confirmar = UtilidadUI.confirmar(
                this,
                "¿Está seguro de eliminar el cliente seleccionado?"
        );

        if (!confirmar) {
            return;
        }

        try {
            boolean resultado = servicio.eliminar(idCliente);

            if (resultado) {
                UtilidadUI.mostrarInformacion(
                        this,
                        "Cliente eliminado correctamente."
                );

                listarClientes();

            } else {
                UtilidadUI.mostrarAdvertencia(
                        this,
                        "No se pudo eliminar el cliente."
                );
            }

        } catch (Exception ex) {
            UtilidadUI.mostrarError(
                    this,
                    "Error al eliminar el cliente.",
                    ex
            );
        }
    }

    private void abrirFormulario(Cliente cliente) {

        FrmClienteCRUD formulario = new FrmClienteCRUD(
                servicio,
                this,
                cliente
        );

        escritorio.add(formulario);
        formulario.setVisible(true);

        try {
            formulario.setSelected(true);
        } catch (java.beans.PropertyVetoException ex) {
            // No se requiere ninguna acción adicional.
        }
    }
    
    public void configurarTabla(){
        modelo = new DefaultTableModel(
                new Object[]{
                    "ID", "Nombres", "Apellidos", "Teléfono", "Dirección"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tbl.setModel(modelo);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbl = new javax.swing.JTable();
        btnNuevo = new javax.swing.JButton();
        txtBuscar = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        btnBuscar = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();
        btnTodos = new javax.swing.JButton();

        setTitle("CLIENTE");

        jPanel1.setBackground(new java.awt.Color(33, 36, 45));

        tbl.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tbl);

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

        btnEliminar.setBackground(new java.awt.Color(62, 66, 75));
        btnEliminar.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminar.setText("ELIMINAR");
        btnEliminar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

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

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 576, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                        .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnTodos, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(22, 22, 22))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEditar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTodos, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(12, Short.MAX_VALUE))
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
        abrirFormulario(null);
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        buscarClientes();
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        editarCliente();
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminarCliente();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    private void btnTodosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTodosActionPerformed
        txtBuscar.setText("");
        listarClientes();
    }//GEN-LAST:event_btnTodosActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JButton btnTodos;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tbl;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
