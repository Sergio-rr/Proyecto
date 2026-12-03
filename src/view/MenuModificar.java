/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package view;

import clases.Componentes;
import clases.Inventario;
import java.awt.CardLayout;
import java.awt.Color;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Módulo de modificación de componentes y categorías.
 * - Si se abre con un componente seleccionado, muestra únicamente la edición de ese componente.
 * - Si se abre sin selección, muestra 2 pestañas: "Modificar componente" (buscando por código)
 *   y "Modificar categoría" (flujo paso a paso con resumen de uso, vista previa y confirmación).
 */
public class MenuModificar extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MenuModificar.class.getName());

    private static final String CARD_SELECCION = "SELECCION";
    private static final String CARD_DECISION = "DECISION";
    private static final String CARD_TABLA = "TABLA";

    private Inventario inv;
    private Componentes componente;
    private String categoriaSeleccionada;
    private String nuevoNombreCategoria;
    private boolean cargandoCategorias = false;
    private boolean actualizandoCodigo = false;
    private boolean modoSoloComponente = false;
    private DefaultTableModel modeloTablaCat;

    /**
     * Creates new form MenuModificar
     */
    public MenuModificar(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        setTitle("Modificar componente o categoría");
        modeloTablaCat = (DefaultTableModel) tablaCompCategoria.getModel();
        configurarEventos();

        setLocationRelativeTo(parent);
    }

    public void setInventario(Inventario invR) {
        this.inv = invR;
        cargarCategoriasEnCombos();
        limpiarComponente();
        mostrarTarjetaCategoria(CARD_SELECCION);
        ajustarVentana();
    }

    public void setInventario(Inventario invR, Componentes comp) {
        setInventario(invR);
        if (comp != null) {
            setComponenteInicial(comp);
        }
    }

    public void setComponenteInicial(Componentes comp) {
        if (comp == null) {
            return;
        }
        modoSoloComponente = true;
        setTitle("Modificar componente");
        if (jTabbedPane1.indexOfComponent(panelTabCategoria) != -1) {
            jTabbedPane1.remove(panelTabCategoria);
        }
        cargarDatosComponente(comp);
        txtCodigo.setEditable(false);
        btnBuscarComp.setVisible(false);
        ajustarVentana();
    }

    private void ajustarVentana() {
        int anchoMin = modoSoloComponente ? 430 : 580;
        int altoMin = modoSoloComponente ? 290 : 440;
        setMinimumSize(new java.awt.Dimension(anchoMin, altoMin));
        pack();
        int ancho = Math.max(getWidth(), anchoMin);
        int alto = Math.max(getHeight(), altoMin);
        setSize(ancho, alto);
        setLocationRelativeTo(getParent());
    }

    private void configurarEventos() {
        txtCodigo.addActionListener(this::btnBuscarCompActionPerformed);
        txtNuevoNombreCat.addActionListener(this::btnContinuarCatActionPerformed);

        txtCodigo.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) { alEditarCodigo(); }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) { alEditarCodigo(); }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) { alEditarCodigo(); }
            }
        );
    }

    private void alEditarCodigo() {
        if (!actualizandoCodigo && !modoSoloComponente) {
            limpiarComponente();
        }
    }

    // ===================== PESTAÑA 1: MODIFICAR COMPONENTE =====================

    private void cargarDatosComponente(Componentes comp) {
        this.componente = comp;
        actualizandoCodigo = true;
        txtCodigo.setText(String.valueOf(comp.getCodigo()));
        actualizandoCodigo = false;

        txtNombre.setText(comp.getNombre());
        txtCantidad.setText(String.valueOf(comp.getCantidad()));
        txtPrecio.setText(String.valueOf(comp.getPrecio()));
        cargarCategoriasEnComboComponente();
        cbCategoria.setSelectedItem(comp.getCategoria());
        habilitarCamposComponente(true);
    }

    private void limpiarComponente() {
        this.componente = null;
        txtNombre.setText("");
        txtCantidad.setText("");
        txtPrecio.setText("");
        habilitarCamposComponente(false);
    }

    private void habilitarCamposComponente(boolean habilitar) {
        txtNombre.setEnabled(habilitar);
        txtCantidad.setEnabled(habilitar);
        txtPrecio.setEnabled(habilitar);
        cbCategoria.setEnabled(habilitar);
        btnGuardar.setEnabled(habilitar);
    }

    private void buscarComponentePorCodigo() {
        if (inv == null) {
            return;
        }
        try {
            int codigo = Integer.parseInt(txtCodigo.getText().trim());
            Componentes c = inv.buscar(codigo);
            if (c == null) {
                limpiarComponente();
                JOptionPane.showMessageDialog(this,
                    "No se encontró un componente con el código: " + codigo,
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            cargarDatosComponente(c);
        } catch (NumberFormatException e) {
            limpiarComponente();
            JOptionPane.showMessageDialog(this,
                "Ingrese un código numérico válido.",
                "Error de formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarCategoriasEnComboComponente() {
        if (inv == null) {
            return;
        }
        cbCategoria.removeAllItems();
        for (String cat : inv.getCategoria()) {
            cbCategoria.addItem(cat);
        }
        cbCategoria.addItem("--Nueva categoria--");
    }

    // ===================== PESTAÑA 2: MODIFICAR CATEGORÍA =====================

    private void mostrarTarjetaCategoria(String nombreTarjeta) {
        CardLayout cl = (CardLayout) panelTabCategoria.getLayout();
        cl.show(panelTabCategoria, nombreTarjeta);
        panelTabCategoria.revalidate();
        panelTabCategoria.repaint();
    }

    private void cargarCategoriasEnCombos() {
        if (inv == null) {
            return;
        }
        cargarCategoriasEnComboComponente();

        cargandoCategorias = true;
        cbCatModificar.removeAllItems();
        for (String cat : inv.getCategoria()) {
            cbCatModificar.addItem(cat);
        }
        cargandoCategorias = false;
        actualizarInfoCategoria();
    }

    private void actualizarInfoCategoria() {
        if (inv == null || cargandoCategorias) {
            return;
        }
        Object item = cbCatModificar.getSelectedItem();
        if (item == null) {
            lblCatNombreVal.setText("-");
            lblCatUsoVal.setText("-");
            lblCatEstado.setText("No hay categorías disponibles.");
            txtNuevoNombreCat.setText("");
            btnContinuarCat.setEnabled(false);
            return;
        }

        String cat = item.toString();
        int cantidad = inv.buscarPorCategoria(cat).size();
        lblCatNombreVal.setText(cat);
        lblCatUsoVal.setText(cantidad + " componente(s)");
        txtNuevoNombreCat.setText(cat);
        btnContinuarCat.setEnabled(true);

        if (cantidad > 0) {
            lblCatEstado.setText("En uso: al renombrar se actualizarán " + cantidad + " componente(s).");
            lblCatEstado.setBackground(new Color(0xFFF2CC));
            lblCatEstado.setForeground(new Color(0x7F6000));
        } else {
            lblCatEstado.setText("Libre: ningún componente usa esta categoría.");
            lblCatEstado.setBackground(new Color(0xE2F0D9));
            lblCatEstado.setForeground(new Color(0x375623));
        }
    }

    private void prepararDecisionCategoria() {
        if (inv == null || categoriaSeleccionada == null || nuevoNombreCategoria == null) {
            return;
        }
        int cantidad = inv.buscarPorCategoria(categoriaSeleccionada).size();
        lblDecisionTitulo.setText("Renombrar: " + categoriaSeleccionada + "  →  " + nuevoNombreCategoria);

        if (cantidad > 0) {
            lblDecisionResumen.setText(
                "<html><div style='width:340px;'>"
                + "<b style='color:#9C5700;'>¡ATENCIÓN!</b> La categoría <b>" + categoriaSeleccionada
                + "</b> está siendo usada actualmente por <b>" + cantidad + " componente(s)</b>.<br><br>"
                + "Si confirmas el cambio, pasará a llamarse <b>" + nuevoNombreCategoria
                + "</b> y <b>todos esos componentes se actualizarán automáticamente</b> (registrándose en el historial).<br><br>"
                + "Puedes revisar primero los componentes afectados o volver atrás.</div></html>"
            );
            btnConfirmarModCat.setText("Renombrar y actualizar");
            btnVerComponentesCat.setEnabled(true);
        } else {
            lblDecisionResumen.setText(
                "<html><div style='width:340px;'>"
                + "La categoría <b>" + categoriaSeleccionada + "</b> no está siendo usada por ningún componente.<br><br>"
                + "Se renombrará a <b>" + nuevoNombreCategoria + "</b> de forma segura sin afectar productos del inventario.</div></html>"
            );
            btnConfirmarModCat.setText("Confirmar cambio");
            btnVerComponentesCat.setEnabled(false);
        }
    }

    private void cargarTablaComponentesCategoria() {
        if (inv == null || categoriaSeleccionada == null) {
            return;
        }
        ArrayList<Object[]> filas = inv.listarPorCategoria(categoriaSeleccionada);
        modeloTablaCat.setRowCount(0);
        for (Object[] f : filas) {
            modeloTablaCat.addRow(new Object[] { f[0], f[1], f[3], f[4], f[5] });
        }
        lblTablaTitulo.setText("Componentes en '" + categoriaSeleccionada + "' que pasarán a '" + nuevoNombreCategoria + "' (" + filas.size() + "):");
    }

    private void ejecutarModificacionCategoria() {
        if (inv == null || categoriaSeleccionada == null || nuevoNombreCategoria == null) {
            return;
        }
        try {
            int cantidad = inv.buscarPorCategoria(categoriaSeleccionada).size();

            if (cantidad > 0) {
                int confirmar = JOptionPane.showConfirmDialog(this,
                    "¡ATENCIÓN!\n\n"
                    + "Se renombrará la categoría '" + categoriaSeleccionada + "' a '" + nuevoNombreCategoria + "'.\n"
                    + "Esto actualizará automáticamente " + cantidad + " componente(s) del inventario y registrará cada cambio en el historial.\n\n"
                    + "¿Desea confirmar esta modificación?",
                    "Confirmar renombrado de categoría",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

                if (confirmar != JOptionPane.YES_OPTION) {
                    return;
                }
            } else {
                int confirmar = JOptionPane.showConfirmDialog(this,
                    "¿Está seguro de renombrar la categoría '" + categoriaSeleccionada + "' a '" + nuevoNombreCategoria + "'?",
                    "Confirmar renombrado de categoría",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

                if (confirmar != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            int actualizados = inv.modificarCategoria(categoriaSeleccionada, nuevoNombreCategoria);
            if (actualizados == -1) {
                JOptionPane.showMessageDialog(this, "No se realizaron cambios.");
            } else if (actualizados == 0) {
                JOptionPane.showMessageDialog(this,
                    "Categoría renombrada a '" + nuevoNombreCategoria + "' correctamente.");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Categoría renombrada a '" + nuevoNombreCategoria + "' correctamente.\nSe actualizaron " + actualizados + " componente(s).");
            }

            categoriaSeleccionada = null;
            nuevoNombreCategoria = null;
            cargarCategoriasEnCombos();
            if (componente != null) {
                cbCategoria.setSelectedItem(componente.getCategoria());
            }
            mostrarTarjetaCategoria(CARD_SELECCION);

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Error de validación",
                JOptionPane.ERROR_MESSAGE);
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

        jTabbedPane1 = new javax.swing.JTabbedPane();
        panelTabComponente = new javax.swing.JPanel();
        txtCodigo = new javax.swing.JTextField();
        btnBuscarComp = new javax.swing.JButton();
        txtCantidad = new javax.swing.JTextField();
        txtPrecio = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        cbCategoria = new javax.swing.JComboBox<>();
        btnGuardar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();
        panelTabCategoria = new javax.swing.JPanel();
        panelCatSeleccion = new javax.swing.JPanel();
        cbCatModificar = new javax.swing.JComboBox<>();
        panelInfoCat = new javax.swing.JPanel();
        lblCatNombre = new javax.swing.JLabel();
        lblCatUso = new javax.swing.JLabel();
        lblCatNombreVal = new javax.swing.JLabel();
        lblCatUsoVal = new javax.swing.JLabel();
        lblCatEstado = new javax.swing.JLabel();
        txtNuevoNombreCat = new javax.swing.JTextField();
        btnContinuarCat = new javax.swing.JButton();
        panelCatDecision = new javax.swing.JPanel();
        panelAdvertenciaCat = new javax.swing.JPanel();
        lblDecisionTitulo = new javax.swing.JLabel();
        lblDecisionResumen = new javax.swing.JLabel();
        btnAtrasSeleccion = new javax.swing.JButton();
        btnVerComponentesCat = new javax.swing.JButton();
        btnConfirmarModCat = new javax.swing.JButton();
        panelCatTabla = new javax.swing.JPanel();
        lblTablaTitulo = new javax.swing.JLabel();
        jScrollPaneCat = new javax.swing.JScrollPane();
        tablaCompCategoria = new javax.swing.JTable();
        btnAtrasDecision = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        txtCodigo.setBorder(javax.swing.BorderFactory.createTitledBorder("Código"));

        btnBuscarComp.setText("Buscar");
        btnBuscarComp.addActionListener(this::btnBuscarCompActionPerformed);

        txtCantidad.setBorder(javax.swing.BorderFactory.createTitledBorder("Cantidad"));

        txtPrecio.setBorder(javax.swing.BorderFactory.createTitledBorder("Precio"));

        txtNombre.setBorder(javax.swing.BorderFactory.createTitledBorder("Nombre"));

        cbCategoria.setBorder(javax.swing.BorderFactory.createTitledBorder("Categoría"));

        btnGuardar.setText("Guardar Cambios");
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);

        btnCerrar.setText("Cerrar");
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);

        javax.swing.GroupLayout panelTabComponenteLayout = new javax.swing.GroupLayout(panelTabComponente);
        panelTabComponente.setLayout(panelTabComponenteLayout);
        panelTabComponenteLayout.setHorizontalGroup(
            panelTabComponenteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabComponenteLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelTabComponenteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNombre)
                    .addComponent(cbCategoria, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelTabComponenteLayout.createSequentialGroup()
                        .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnBuscarComp)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtCantidad, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPrecio, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE))
                    .addGroup(panelTabComponenteLayout.createSequentialGroup()
                        .addComponent(btnGuardar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCerrar)))
                .addContainerGap())
        );
        panelTabComponenteLayout.setVerticalGroup(
            panelTabComponenteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabComponenteLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelTabComponenteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscarComp, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 100, Short.MAX_VALUE)
                .addGroup(panelTabComponenteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar)
                    .addComponent(btnCerrar))
                .addContainerGap())
        );

        jTabbedPane1.addTab("Modificar componente", panelTabComponente);

        panelTabCategoria.setLayout(new java.awt.CardLayout());

        cbCatModificar.setBorder(javax.swing.BorderFactory.createTitledBorder("Seleccione una categoría"));
        cbCatModificar.addActionListener(this::cbCatModificarActionPerformed);

        panelInfoCat.setBorder(javax.swing.BorderFactory.createTitledBorder("Resumen de la categoría seleccionada"));

        lblCatNombre.setText("Categoría actual:");

        lblCatUso.setText("Componentes usando esta categoría:");

        lblCatNombreVal.setText("-");

        lblCatUsoVal.setText("-");

        lblCatEstado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCatEstado.setText("-");
        lblCatEstado.setOpaque(true);

        javax.swing.GroupLayout panelInfoCatLayout = new javax.swing.GroupLayout(panelInfoCat);
        panelInfoCat.setLayout(panelInfoCatLayout);
        panelInfoCatLayout.setHorizontalGroup(
            panelInfoCatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelInfoCatLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelInfoCatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblCatEstado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelInfoCatLayout.createSequentialGroup()
                        .addGroup(panelInfoCatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblCatNombre)
                            .addComponent(lblCatUso))
                        .addGap(18, 18, 18)
                        .addGroup(panelInfoCatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblCatUsoVal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblCatNombreVal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        panelInfoCatLayout.setVerticalGroup(
            panelInfoCatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelInfoCatLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelInfoCatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCatNombre)
                    .addComponent(lblCatNombreVal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelInfoCatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCatUso)
                    .addComponent(lblCatUsoVal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblCatEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        txtNuevoNombreCat.setBorder(javax.swing.BorderFactory.createTitledBorder("Nuevo nombre de la categoría"));

        btnContinuarCat.setText("Continuar");
        btnContinuarCat.addActionListener(this::btnContinuarCatActionPerformed);

        javax.swing.GroupLayout panelCatSeleccionLayout = new javax.swing.GroupLayout(panelCatSeleccion);
        panelCatSeleccion.setLayout(panelCatSeleccionLayout);
        panelCatSeleccionLayout.setHorizontalGroup(
            panelCatSeleccionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCatSeleccionLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelCatSeleccionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbCatModificar, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelInfoCat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtNuevoNombreCat)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCatSeleccionLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnContinuarCat, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        panelCatSeleccionLayout.setVerticalGroup(
            panelCatSeleccionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCatSeleccionLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cbCatModificar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelInfoCat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNuevoNombreCat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 24, Short.MAX_VALUE)
                .addComponent(btnContinuarCat)
                .addContainerGap())
        );

        panelTabCategoria.add(panelCatSeleccion, "SELECCION");

        panelAdvertenciaCat.setBorder(javax.swing.BorderFactory.createTitledBorder("Confirmación de modificación"));

        lblDecisionTitulo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDecisionTitulo.setText("Renombrar categoría");

        lblDecisionResumen.setText("-");
        lblDecisionResumen.setVerticalAlignment(javax.swing.SwingConstants.TOP);

        javax.swing.GroupLayout panelAdvertenciaCatLayout = new javax.swing.GroupLayout(panelAdvertenciaCat);
        panelAdvertenciaCat.setLayout(panelAdvertenciaCatLayout);
        panelAdvertenciaCatLayout.setHorizontalGroup(
            panelAdvertenciaCatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAdvertenciaCatLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelAdvertenciaCatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDecisionTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblDecisionResumen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        panelAdvertenciaCatLayout.setVerticalGroup(
            panelAdvertenciaCatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAdvertenciaCatLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDecisionTitulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblDecisionResumen, javax.swing.GroupLayout.DEFAULT_SIZE, 195, Short.MAX_VALUE)
                .addContainerGap())
        );

        btnAtrasSeleccion.setText("Atrás");
        btnAtrasSeleccion.addActionListener(this::btnAtrasSeleccionActionPerformed);

        btnVerComponentesCat.setText("Ver componentes");
        btnVerComponentesCat.addActionListener(this::btnVerComponentesCatActionPerformed);

        btnConfirmarModCat.setText("Renombrar y actualizar");
        btnConfirmarModCat.addActionListener(this::btnConfirmarModCatActionPerformed);

        javax.swing.GroupLayout panelCatDecisionLayout = new javax.swing.GroupLayout(panelCatDecision);
        panelCatDecision.setLayout(panelCatDecisionLayout);
        panelCatDecisionLayout.setHorizontalGroup(
            panelCatDecisionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCatDecisionLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelCatDecisionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelAdvertenciaCat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelCatDecisionLayout.createSequentialGroup()
                        .addComponent(btnAtrasSeleccion)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnVerComponentesCat)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnConfirmarModCat)))
                .addContainerGap())
        );
        panelCatDecisionLayout.setVerticalGroup(
            panelCatDecisionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCatDecisionLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelAdvertenciaCat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(panelCatDecisionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAtrasSeleccion)
                    .addComponent(btnVerComponentesCat)
                    .addComponent(btnConfirmarModCat))
                .addContainerGap())
        );

        panelTabCategoria.add(panelCatDecision, "DECISION");

        lblTablaTitulo.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTablaTitulo.setText("Componentes afectados:");

        tablaCompCategoria.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Nombre", "Stock", "Precio", "Fecha"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPaneCat.setViewportView(tablaCompCategoria);

        btnAtrasDecision.setText("Atrás");
        btnAtrasDecision.addActionListener(this::btnAtrasDecisionActionPerformed);

        javax.swing.GroupLayout panelCatTablaLayout = new javax.swing.GroupLayout(panelCatTabla);
        panelCatTabla.setLayout(panelCatTablaLayout);
        panelCatTablaLayout.setHorizontalGroup(
            panelCatTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCatTablaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelCatTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPaneCat, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE)
                    .addComponent(lblTablaTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelCatTablaLayout.createSequentialGroup()
                        .addComponent(btnAtrasDecision, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        panelCatTablaLayout.setVerticalGroup(
            panelCatTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCatTablaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTablaTitulo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPaneCat, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnAtrasDecision)
                .addContainerGap())
        );

        panelTabCategoria.add(panelCatTabla, "TABLA");

        jTabbedPane1.addTab("Modificar categoría", panelTabCategoria);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarCompActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarCompActionPerformed
        buscarComponentePorCodigo();
    }//GEN-LAST:event_btnBuscarCompActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        if (componente == null) {
            JOptionPane.showMessageDialog(this,
                "Primero busque un componente por su código.",
                "Modificar componente", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String nombre = txtNombre.getText().trim();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            double precio = Double.parseDouble(txtPrecio.getText().trim());

            String catSeleccionada = cbCategoria.getSelectedItem().toString();
            boolean esNuevaCategoria = false;
            if (catSeleccionada.equals("--Nueva categoria--")) {
                String nuevaCat = JOptionPane.showInputDialog(this, "Ingrese el nombre de la nueva categoría:");
                if (nuevaCat == null || nuevaCat.trim().isEmpty()) {
                    return;
                }
                catSeleccionada = nuevaCat.trim();
                esNuevaCategoria = true;
            }

            boolean huboCambios = inv.modificarComponente(componente.getCodigo(), nombre, cantidad, precio, catSeleccionada, esNuevaCategoria);

            if (huboCambios) {
                JOptionPane.showMessageDialog(this, "Componente modificado correctamente.");
            } else {
                JOptionPane.showMessageDialog(this, "No se realizaron cambios.");
            }

            if (modoSoloComponente) {
                this.dispose();
                return;
            }

            cargarCategoriasEnCombos();
            cbCategoria.setSelectedItem(componente.getCategoria());

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Verifique que Cantidad y Precio sean valores numericos validos.",
                "Error de formato: ",
                JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Error de validación",
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    private void cbCatModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbCatModificarActionPerformed
        actualizarInfoCategoria();
    }//GEN-LAST:event_cbCatModificarActionPerformed

    private void btnContinuarCatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnContinuarCatActionPerformed
        if (inv == null || cbCatModificar.getSelectedItem() == null) {
            return;
        }
        String catActual = cbCatModificar.getSelectedItem().toString();
        String nuevoNombre = txtNuevoNombreCat.getText().trim();

        try {
            boolean hayCambio = inv.validarRenombrarCategoria(catActual, nuevoNombre);
            if (!hayCambio) {
                JOptionPane.showMessageDialog(this,
                    "El nuevo nombre es igual al nombre actual. Ingrese un nombre diferente.",
                    "Modificar categoría", JOptionPane.WARNING_MESSAGE);
                return;
            }
            categoriaSeleccionada = catActual;
            nuevoNombreCategoria = nuevoNombre;
            prepararDecisionCategoria();
            mostrarTarjetaCategoria(CARD_DECISION);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Error de validación",
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnContinuarCatActionPerformed

    private void btnAtrasSeleccionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAtrasSeleccionActionPerformed
        mostrarTarjetaCategoria(CARD_SELECCION);
    }//GEN-LAST:event_btnAtrasSeleccionActionPerformed

    private void btnVerComponentesCatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerComponentesCatActionPerformed
        cargarTablaComponentesCategoria();
        mostrarTarjetaCategoria(CARD_TABLA);
    }//GEN-LAST:event_btnVerComponentesCatActionPerformed

    private void btnConfirmarModCatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmarModCatActionPerformed
        ejecutarModificacionCategoria();
    }//GEN-LAST:event_btnConfirmarModCatActionPerformed

    private void btnAtrasDecisionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAtrasDecisionActionPerformed
        prepararDecisionCategoria();
        mostrarTarjetaCategoria(CARD_DECISION);
    }//GEN-LAST:event_btnAtrasDecisionActionPerformed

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
                MenuModificar dialog = new MenuModificar(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton btnAtrasDecision;
    private javax.swing.JButton btnAtrasSeleccion;
    private javax.swing.JButton btnBuscarComp;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnConfirmarModCat;
    private javax.swing.JButton btnContinuarCat;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnVerComponentesCat;
    private javax.swing.JComboBox<String> cbCatModificar;
    private javax.swing.JComboBox<String> cbCategoria;
    private javax.swing.JScrollPane jScrollPaneCat;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblCatEstado;
    private javax.swing.JLabel lblCatNombre;
    private javax.swing.JLabel lblCatNombreVal;
    private javax.swing.JLabel lblCatUso;
    private javax.swing.JLabel lblCatUsoVal;
    private javax.swing.JLabel lblDecisionResumen;
    private javax.swing.JLabel lblDecisionTitulo;
    private javax.swing.JLabel lblTablaTitulo;
    private javax.swing.JPanel panelAdvertenciaCat;
    private javax.swing.JPanel panelCatDecision;
    private javax.swing.JPanel panelCatSeleccion;
    private javax.swing.JPanel panelCatTabla;
    private javax.swing.JPanel panelInfoCat;
    private javax.swing.JPanel panelTabCategoria;
    private javax.swing.JPanel panelTabComponente;
    private javax.swing.JTable tablaCompCategoria;
    private javax.swing.JTextField txtCantidad;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtNuevoNombreCat;
    private javax.swing.JTextField txtPrecio;
    // End of variables declaration//GEN-END:variables
}
