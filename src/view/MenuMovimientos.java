/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package view;

import clases.Componentes;
import clases.Inventario;
import java.awt.Color;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Módulo independiente de movimientos (entradas y salidas) y alertas de stock crítico.
 * - Pestaña "Movimientos": ficha previa del componente, registro de entrada o salida y banner de alerta.
 * - Pestaña "Alertas de stock": reporte de los componentes con stock crítico (<= Inventario.STOCK_CRITICO).
 */

public class MenuMovimientos extends javax.swing.JDialog {
    
    private Inventario inv;
    private Componentes componente; // componente cuya ficha está cargada (null si no hay ficha)
    private Color colorNormal;
    private DefaultTableModel modelo;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MenuMovimientos.class.getName());

    /**
     * Creates new form MenuMovimientos
     */
    public MenuMovimientos(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
    initComponents();

    setTitle("Movimientos y alertas de stock");

    colorNormal = lblStock.getForeground();
    modelo = (DefaultTableModel) tablaAlertas.getModel();
    tablaAlertas.setDefaultEditor(Object.class, null); // Tabla de solo lectura (sin edición con doble clic)

    lblBanner.setVisible(false);

    configurarEventos();//Limpia inmediatamente la ficha cuando el txtCodigo es modificado

    setLocationRelativeTo(parent);
    }
    
    // Recibe el inventario y carga el reporte de stock crítico
    public void setInventario(Inventario invR) {
        this.inv = invR;
        actualizarAlertas();
    }
    //Precarga el componente seleccionado en la tabla de la ventana principal
    public void setCodigoInicial(int codigo) {
        txtCodigo.setText(String.valueOf(codigo));
        cargarFicha();
    }
    
    private void configurarEventos() { //Limpia inmediatamente la ficha cuando el txtCodigo es modificado
        txtCodigo.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {

                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {limpiarFicha();}

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {limpiarFicha();}

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {limpiarFicha();}
            }
        );
    }
    
    private void cargarFicha() {
        try {
            int codigo = Integer.parseInt(txtCodigo.getText().trim());
            Componentes c = inv.buscar(codigo);
            if (c == null) {
                limpiarFicha();
                JOptionPane.showMessageDialog(this,
                    "No se encontró un componente con el código: " + codigo,
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            componente = c;
            mostrarFicha();
        } catch (NumberFormatException e) {
            limpiarFicha();
            JOptionPane.showMessageDialog(this,
                "Ingrese un código numérico válido.",
                "Error de formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarFicha() {
        lblN.setText(componente.getNombre());
        lblC.setText(componente.getCategoria());
        lblP.setText(String.format("S/. %.2f", componente.getPrecio()));
        lblS.setText(String.valueOf(componente.getCantidad()));
        if (inv.esStockCritico(componente)) {
            lblS.setText(componente.getCantidad() + "  (stock crítico)");
            lblS.setForeground(new Color(0xC00000));
        } else {
            lblS.setForeground(colorNormal);
        }
    }
    
    private void limpiarFicha() {
        componente = null;
        lblN.setText("-");
        lblC.setText("-");
        lblS.setText("-");
        lblS.setForeground(colorNormal);
        lblP.setText("-");
    }

    // ---------------- Movimiento ----------------
    private void registrarMovimiento() {
        if (componente == null) {
            JOptionPane.showMessageDialog(this,
                "Primero busque un componente por su código para ver su ficha.",
                "Movimientos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int unidades = Integer.parseInt(txtUnidades.getText().trim());
            boolean esEntrada = rbEntrada.isSelected();
            int stockAnterior = componente.getCantidad();

            int nuevoStock = inv.registrarMovimiento(componente.getCodigo(), esEntrada, unidades);

            mostrarFicha();
            txtUnidades.setText("");
            actualizarAlertas();

            if (inv.esStockCritico(componente)) {
                mostrarBanner("¡STOCK CRÍTICO! " + componente.getNombre() + " quedó con " + nuevoStock + " unidad(es). Reponer.");
            } else {
                ocultarBanner();
            }
            JOptionPane.showMessageDialog(this,
                (esEntrada ? "Entrada" : "Salida") + " registrada correctamente. Stock: " + stockAnterior + " → " + nuevoStock + ".");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Ingrese una cantidad entera válida.",
                "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Error de validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- Banner y reporte de alertas ----------------
    private void mostrarBanner(String texto) {
        lblBanner.setText(texto);
        lblBanner.setVisible(true);
        pack();
    }

    private void ocultarBanner() {
        lblBanner.setVisible(false);
        pack();
    }
    
    private void actualizarAlertas() {
        if (inv == null) {
            return;
        }
        ArrayList<Object[]> filas = inv.listarStockCritico();
        modelo.setRowCount(0);
        for (Object[] f : filas) {
            modelo.addRow(new Object[]{f[0], f[1], f[2], f[3], f[4]});
        }

        if (filas.isEmpty()) {
            lblResumen.setText("Sin alertas: no hay componentes con stock crítico (≤ " + Inventario.STOCK_CRITICO + " unidades).");
            lblResumen.setBackground(new Color(0xE2F0D9));
            lblResumen.setForeground(new Color(0x375623));
            jTabbedPane1.setTitleAt(1, "Alertas de stock");
        } else {
            lblResumen.setText("ALERTA: " + filas.size() + " componente(s) con stock crítico (≤ " + Inventario.STOCK_CRITICO + " unidades).");
            lblResumen.setBackground(new Color(0xFBE5D6));
            lblResumen.setForeground(new Color(0xC00000));
            jTabbedPane1.setTitleAt(1, "Alertas de stock (" + filas.size() + ")");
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

        buttonGroup1 = new javax.swing.ButtonGroup();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        txtCodigo = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        lblNombre = new javax.swing.JLabel();
        lblCategoria = new javax.swing.JLabel();
        lblStock = new javax.swing.JLabel();
        lblPrecio = new javax.swing.JLabel();
        lblN = new javax.swing.JLabel();
        lblC = new javax.swing.JLabel();
        lblS = new javax.swing.JLabel();
        lblP = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        rbEntrada = new javax.swing.JRadioButton();
        rbSalida = new javax.swing.JRadioButton();
        txtUnidades = new javax.swing.JTextField();
        btnRegistrar = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaAlertas = new javax.swing.JTable();
        lblResumen = new javax.swing.JLabel();
        lblBanner = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        txtCodigo.setBorder(javax.swing.BorderFactory.createTitledBorder("Código del componente"));

        btnBuscar.setText("Ver ficha");
        btnBuscar.addActionListener(this::btnBuscarActionPerformed);

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder("Ficha del componente (antes del movimiento)"));

        lblNombre.setText("Nombre:");

        lblCategoria.setText("Categoria:");

        lblStock.setText("Stock:");

        lblPrecio.setText("Precio:");
        lblPrecio.setToolTipText("");

        lblN.setText("-");

        lblC.setText("-");

        lblS.setText("-");

        lblP.setText("-");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNombre)
                    .addComponent(lblCategoria)
                    .addComponent(lblStock)
                    .addComponent(lblPrecio))
                .addGap(135, 135, 135)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblP)
                    .addComponent(lblS)
                    .addComponent(lblC)
                    .addComponent(lblN))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNombre)
                    .addComponent(lblN))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCategoria)
                    .addComponent(lblC))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStock)
                    .addComponent(lblS))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPrecio)
                    .addComponent(lblP))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder("Tipo de movimiento"));

        buttonGroup1.add(rbEntrada);
        rbEntrada.setSelected(true);
        rbEntrada.setText("Entrada (reposición / compra)");

        buttonGroup1.add(rbSalida);
        rbSalida.setText("Salida (despacho / venta)");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(rbEntrada)
                .addGap(18, 18, 18)
                .addComponent(rbSalida)
                .addContainerGap(61, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbEntrada)
                    .addComponent(rbSalida))
                .addContainerGap(17, Short.MAX_VALUE))
        );

        txtUnidades.setBorder(javax.swing.BorderFactory.createTitledBorder("Cantidad de unidades"));

        btnRegistrar.setLabel("Registrar movimiento");
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnBuscar))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(txtUnidades, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnRegistrar)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtUnidades, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btnRegistrar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(1, 1, 1)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Movimientos", jPanel2);

        tablaAlertas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Codigo", "Nombre", "Categoria", "Stock", "Precio (S/)"
            }
        ));
        jScrollPane1.setViewportView(tablaAlertas);

        lblResumen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblResumen.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblResumen.setText("-");
        lblResumen.setOpaque(true);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(lblResumen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 431, Short.MAX_VALUE))
                .addContainerGap(7, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblResumen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Alertas de Stock", jPanel1);

        lblBanner.setBackground(new java.awt.Color(204, 0, 51));
        lblBanner.setForeground(new java.awt.Color(255, 255, 255));
        lblBanner.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBanner.setText("jLabel2");
        lblBanner.setOpaque(true);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTabbedPane1)
                    .addComponent(lblBanner, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblBanner, javax.swing.GroupLayout.DEFAULT_SIZE, 39, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 351, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    
    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        // TODO add your handling code here:
        cargarFicha();
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        // TODO add your handling code here:
        registrarMovimiento();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                MenuMovimientos dialog = new MenuMovimientos(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblBanner;
    private javax.swing.JLabel lblC;
    private javax.swing.JLabel lblCategoria;
    private javax.swing.JLabel lblN;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblP;
    private javax.swing.JLabel lblPrecio;
    private javax.swing.JLabel lblResumen;
    private javax.swing.JLabel lblS;
    private javax.swing.JLabel lblStock;
    private javax.swing.JRadioButton rbEntrada;
    private javax.swing.JRadioButton rbSalida;
    private javax.swing.JTable tablaAlertas;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtUnidades;
    // End of variables declaration//GEN-END:variables
}
