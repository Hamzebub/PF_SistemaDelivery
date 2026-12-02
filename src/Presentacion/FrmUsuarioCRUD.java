package Presentacion;

import entidad.Cliente;
import entidad.Rol;
import entidad.Usuario;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import logica.ServicioCliente;
import logica.ServicioUsuario;
import util.UtilidadUI;

public class FrmUsuarioCRUD extends javax.swing.JInternalFrame {

    private final ServicioUsuario servicio;
    private final ServicioCliente servicioCliente;
    private final FrmUsuarioLista ventanaLista;
    private final Usuario usuarioEditar;

    public FrmUsuarioCRUD(ServicioUsuario servicio,
            ServicioCliente servicioCliente,
            FrmUsuarioLista ventanaLista,
            Usuario usuario) {

        this.servicio = servicio;
        this.servicioCliente = servicioCliente;
        this.ventanaLista = ventanaLista;
        this.usuarioEditar = usuario;
        initComponents();

        configurarComboClientes();
        cargarRoles();
        cargarClientes();
        

        if (usuario != null) {
            cargarDatos();
        }

        setLocation(100, 70);
    }

    private void cargarRoles() {

        cboRol.removeAllItems();

        for (Rol rol : Rol.values()) {
            cboRol.addItem(rol);
        }

        cboRol.setSelectedItem(Rol.CLIENTE);
    }

    private void configurarComboClientes() {

        cboCliente.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> lista,
                    Object valor,
                    int indice,
                    boolean seleccionado,
                    boolean enfocado) {

                super.getListCellRendererComponent(
                        lista, valor, indice, seleccionado, enfocado
                );

                if (valor instanceof Cliente cliente) {
                    setText(cliente.getNombres() + " " + cliente.getApellidos());
                }

                return this;
            }
        });
    }

    private void cargarClientes() {

        try {
            List<Cliente> clientes = servicioCliente.listar();

            DefaultComboBoxModel<Cliente> modeloClientes
                    = new DefaultComboBoxModel<>();

            for (Cliente cliente : clientes) {
                modeloClientes.addElement(cliente);
            }

            cboCliente.setModel(modeloClientes);

            actualizarClienteHabilitado();

        } catch (Exception ex) {
            UtilidadUI.mostrarError(
                    this,
                    "Error al cargar los clientes.",
                    ex
            );
        }
    }

    private void cargarDatos() {

        txtIdUsuario.setText(
                String.valueOf(usuarioEditar.getIdUsuario())
        );

        txtUsername.setText(usuarioEditar.getUsername());

        cboRol.setSelectedItem(usuarioEditar.getRol());

        chkActivo.setSelected(usuarioEditar.isActivo());

        if (usuarioEditar.getCliente() != null) {
            cboCliente.setSelectedItem(usuarioEditar.getCliente());
        }

        actualizarClienteHabilitado();
    }

    private void actualizarClienteHabilitado() {

        Rol rol = (Rol) cboRol.getSelectedItem();

        boolean esCliente = rol == Rol.CLIENTE;

        cboCliente.setEnabled(esCliente);
    }

    private void guardarUsuario() {

        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        Rol rol = (Rol) cboRol.getSelectedItem();

        Cliente cliente = null;

        if (rol == Rol.CLIENTE) {
            cliente = (Cliente) cboCliente.getSelectedItem();

            if (cliente == null) {
                UtilidadUI.mostrarAdvertencia(
                        this,
                        "Seleccione un cliente para el usuario."
                );
                return;
            }
        }

        if (username.isEmpty()) {
            UtilidadUI.mostrarAdvertencia(
                    this,
                    "Ingrese el nombre de usuario."
            );
            return;
        }

        if (usuarioEditar == null && password.isEmpty()) {
            UtilidadUI.mostrarAdvertencia(
                    this,
                    "Ingrese una contraseña."
            );
            return;
        }

        try {

            boolean resultado;

            if (usuarioEditar == null) {

                Usuario usuario = new Usuario(
                        0,
                        username,
                        null,
                        rol,
                        cliente,
                        true
                );

                resultado = servicio.registrar(usuario, password);

            } else {

                usuarioEditar.setUsername(username);
                usuarioEditar.setRol(rol);
                usuarioEditar.setCliente(cliente);
                usuarioEditar.setActivo(chkActivo.isSelected());

                resultado = servicio.actualizar(usuarioEditar);

                if (resultado && !password.isEmpty()) {
                    resultado = servicio.cambiarPassword(
                            usuarioEditar.getIdUsuario(),
                            password
                    );
                }
            }

            if (resultado) {

                UtilidadUI.mostrarInformacion(
                        this,
                        usuarioEditar == null
                                ? "Usuario registrado correctamente."
                                : "Usuario actualizado correctamente."
                );

                ventanaLista.listarUsuarios();
                dispose();

            } else {

                UtilidadUI.mostrarAdvertencia(
                        this,
                        "No se pudo guardar el usuario."
                );
            }

        } catch (IllegalArgumentException ex) {

            UtilidadUI.mostrarAdvertencia(
                    this,
                    ex.getMessage()
            );

        } catch (RuntimeException ex) {

            UtilidadUI.mostrarError(
                    this,
                    "Error al guardar el usuario.",
                    ex
            );
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        txtIdUsuario = new javax.swing.JTextField();
        txtUsername = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        btnGuardar2 = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();
        txtPassword = new javax.swing.JPasswordField();
        chkActivo = new javax.swing.JCheckBox();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        cboRol = new javax.swing.JComboBox<>();
        cboCliente = new javax.swing.JComboBox<>();

        setTitle("CRUD");

        jPanel3.setBackground(new java.awt.Color(33, 36, 45));

        jLabel10.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("ID:");

        txtIdUsuario.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        txtIdUsuario.setEnabled(false);

        txtUsername.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N

        jLabel11.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Usuario:");

        jLabel12.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("Clave:");

        btnGuardar2.setBackground(new java.awt.Color(62, 66, 75));
        btnGuardar2.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnGuardar2.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar2.setText("GUARDAR");
        btnGuardar2.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnGuardar2.addActionListener(this::btnGuardar2ActionPerformed);

        btnCerrar.setBackground(new java.awt.Color(62, 66, 75));
        btnCerrar.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        btnCerrar.setForeground(new java.awt.Color(255, 255, 255));
        btnCerrar.setText("CERRAR");
        btnCerrar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);

        txtPassword.setPreferredSize(new java.awt.Dimension(64, 23));

        jLabel13.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("Activo:");

        jLabel14.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("Rol:");

        jLabel15.setFont(new java.awt.Font("Palatino Linotype", 0, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(255, 255, 255));
        jLabel15.setText("Cliente:");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(179, 179, 179)
                        .addComponent(btnGuardar2, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel10)
                            .addComponent(jLabel11)
                            .addComponent(jLabel12)
                            .addComponent(jLabel13)
                            .addComponent(jLabel14)
                            .addComponent(jLabel15))
                        .addGap(23, 23, 23)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cboCliente, 0, 456, Short.MAX_VALUE)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(chkActivo)
                                .addComponent(txtPassword, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txtIdUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtUsername)
                                .addComponent(cboRol, 0, 456, Short.MAX_VALUE)))))
                .addGap(46, 46, 46))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addComponent(jLabel10)
                        .addGap(13, 13, 13))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(txtIdUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel14)
                    .addComponent(cboRol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(cboCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel13, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(chkActivo, javax.swing.GroupLayout.Alignment.TRAILING))
                .addGap(23, 23, 23)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(32, 32, 32))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    private void btnGuardar2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardar2ActionPerformed
        guardarUsuario();
    }//GEN-LAST:event_btnGuardar2ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnGuardar1;
    private javax.swing.JButton btnGuardar2;
    private javax.swing.JComboBox<Cliente> cboCliente;
    private javax.swing.JComboBox<Rol> cboRol;
    private javax.swing.JCheckBox chkActivo;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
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
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtApellidos1;
    private javax.swing.JTextField txtIdCliente;
    private javax.swing.JTextField txtIdCliente1;
    private javax.swing.JTextField txtIdUsuario;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtNombres1;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtTelefono;
    private javax.swing.JTextField txtTelefono1;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
