/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package view;

import clases.Componentes;
import clases.Inventario;
import java.awt.CardLayout;
import java.awt.Color;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Módulo de eliminación de componentes y categorías.
 * - Pestaña "Eliminar componente": ficha previa del componente y confirmación.
 * - Pestaña "Eliminar categoría": selección, resumen de uso, vista previa en tabla y confirmación reforzada.
 */
public class MenuEliminar extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MenuEliminar.class.getName());
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String CARD_SELECCION = "SELECCION";
    private static final String CARD_DECISION = "DECISION";
    private static final String CARD_TABLA = "TABLA";

    private Inventario inv;
    private Componentes componente;
    private String categoriaSeleccionada;
    private boolean cargandoCategorias = false;
    private boolean modoSoloComponente = false;
    private DefaultTableModel modeloTablaCat;

    /**
     * Creates new form MenuEliminar
     */
    public MenuEliminar(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        setTitle("Eliminar componente o categoría");
        modeloTablaCat = (DefaultTableModel) tablaCompCategoria.getModel();
        lblAvisoStock.setVisible(false);
        configurarEventos();

        setLocationRelativeTo(parent);
    }

    public void setInventario(Inventario invR) {
        this.inv = invR;
        cargarCategoriasEnCombo();
        mostrarTarjetaCategoria(CARD_SELECCION);
        ajustarVentana();
    }

    public void setCodigoInicial(int codigo) {
        modoSoloComponente = true;
        setTitle("Eliminar componente");
        if (jTabbedPane1.indexOfComponent(panelTabCategoria) != -1) {
            jTabbedPane1.remove(panelTabCategoria);
        }
        txtCodigo.setText(String.valueOf(codigo));
        cargarFicha();
        txtCodigo.setEditable(false);
        btnBuscarComp.setVisible(false);
        ajustarVentana();
    }

    private void ajustarVentana() {
        int anchoMin = modoSoloComponente ? 480 : 580;
        int altoMin = modoSoloComponente ? 340 : 400;
        setMinimumSize(new java.awt.Dimension(anchoMin, altoMin));
        pack();
        int ancho = Math.max(getWidth(), anchoMin);
        int alto = Math.max(getHeight(), altoMin);
        setSize(ancho, alto);
        setLocationRelativeTo(getParent());
    }

    private void configurarEventos() {
        txtCodigo.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) { limpiarFicha(); }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) { limpiarFicha(); }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) { limpiarFicha(); }
            }
        );
    }

    // ===================== PESTAÑA 1: ELIMINAR COMPONENTE =====================

    private void cargarFicha() {
        if (inv == null) {
            return;
        }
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
        lblNombreVal.setText(componente.getNombre());
        lblCategoriaVal.setText(componente.getCategoria());
        lblStockVal.setText(String.valueOf(componente.getCantidad()));
        lblPrecioVal.setText(String.format("S/. %.2f", componente.getPrecio()));
        lblFechaVal.setText(componente.getFecha() != null ? componente.getFecha().format(FORMATO_FECHA) : "-");

        if (componente.getCantidad() > 0) {
            lblAvisoStock.setText("ATENCIÓN: Este componente aún tiene " + componente.getCantidad() + " unidad(es) en stock.");
            lblAvisoStock.setVisible(true);
        } else {
            lblAvisoStock.setVisible(false);
        }
    }

    private void limpiarFicha() {
        componente = null;
        lblNombreVal.setText("-");
        lblCategoriaVal.setText("-");
        lblStockVal.setText("-");
        lblPrecioVal.setText("-");
        lblFechaVal.setText("-");
        lblAvisoStock.setVisible(false);
    }

    private void eliminarComponenteSeleccionado() {
        if (componente == null) {
            JOptionPane.showMessageDialog(this,
                "Primero busque un componente por su código para ver su ficha.",
                "Eliminar componente", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String mensaje = "¿Está seguro de eliminar el siguiente componente?\n\n"
            + "Código: " + componente.getCodigo() + "\n"
            + "Nombre: " + componente.getNombre() + "\n"
            + "Categoría: " + componente.getCategoria() + "\n"
            + "Stock actual: " + componente.getCantidad() + " unidad(es)";

        if (componente.getCantidad() > 0) {
            mensaje += "\n\n¡Advertencia! El componente todavía cuenta con existencias en stock.";
        }

        int confirmar = JOptionPane.showConfirmDialog(this,
            mensaje,
            "Confirmar eliminación de componente",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirmar == JOptionPane.YES_OPTION) {
            inv.eliminar(componente);
            JOptionPane.showMessageDialog(this, "Componente eliminado correctamente.");
            if (modoSoloComponente) {
                this.dispose();
                return;
            }
            txtCodigo.setText("");
            limpiarFicha();
            actualizarInfoCategoria();
            if (categoriaSeleccionada != null) {
                prepararDecisionCategoria();
                cargarTablaComponentesCategoria();
            }
        }
    }

    // ===================== PESTAÑA 2: ELIMINAR CATEGORÍA =====================

    private void mostrarTarjetaCategoria(String nombreTarjeta) {
        CardLayout cl = (CardLayout) panelTabCategoria.getLayout();
        cl.show(panelTabCategoria, nombreTarjeta);
        panelTabCategoria.revalidate();
        panelTabCategoria.repaint();
    }

    private void cargarCategoriasEnCombo() {
        if (inv == null) {
            return;
        }
        cargandoCategorias = true;
        cbCategoria.removeAllItems();
        for (String cat : inv.getCategoria()) {
            cbCategoria.addItem(cat);
        }
        cargandoCategorias = false;
        actualizarInfoCategoria();
    }

    private void actualizarInfoCategoria() {
        if (inv == null || cargandoCategorias) {
            return;
        }
        Object item = cbCategoria.getSelectedItem();
        if (item == null) {
            lblCatNombreVal.setText("-");
            lblCatUsoVal.setText("-");
            lblCatEstado.setText("No hay categorías disponibles.");
            btnContinuarCat.setEnabled(false);
            return;
        }

        String cat = item.toString();
        int cantidad = inv.buscarPorCategoria(cat).size();
        lblCatNombreVal.setText(cat);
        lblCatUsoVal.setText(cantidad + " componente(s)");

        if (inv.getCategoria().size() <= 1) {
            lblCatEstado.setText("No se puede eliminar la última categoría del sistema.");
            lblCatEstado.setBackground(new Color(0xFBE5D6));
            lblCatEstado.setForeground(new Color(0xC00000));
            btnContinuarCat.setEnabled(false);
        } else if (cantidad > 0) {
            lblCatEstado.setText("En uso: " + cantidad + " componente(s) pertenecen a esta categoría.");
            lblCatEstado.setBackground(new Color(0xFBE5D6));
            lblCatEstado.setForeground(new Color(0xC00000));
            btnContinuarCat.setEnabled(true);
        } else {
            lblCatEstado.setText("Libre: ningún componente usa esta categoría.");
            lblCatEstado.setBackground(new Color(0xE2F0D9));
            lblCatEstado.setForeground(new Color(0x375623));
            btnContinuarCat.setEnabled(true);
        }
    }

    private void prepararDecisionCategoria() {
        if (inv == null || categoriaSeleccionada == null) {
            return;
        }
        int cantidad = inv.buscarPorCategoria(categoriaSeleccionada).size();
        lblDecisionTitulo.setText("Categoría seleccionada: " + categoriaSeleccionada);

        if (cantidad > 0) {
            lblDecisionResumen.setText(
                "<html><div style='width:340px;'>"
                + "<b style='color:#B00000;'>¡ADVERTENCIA!</b> Esta categoría está siendo usada actualmente por "
                + "<b>" + cantidad + " componente(s)</b>.<br><br>"
                + "Si decides eliminarla, <b>también se borrarán permanentemente todos los componentes</b> que pertenecen a esta categoría.<br><br>"
                + "Puedes revisar primero los componentes afectados o volver atrás.</div></html>"
            );
            btnEliminarCatDefinitivo.setText("Eliminar categoría y componentes");
            btnVerComponentesCat.setEnabled(true);
        } else {
            lblDecisionResumen.setText(
                "<html><div style='width:340px;'>"
                + "La categoría <b>" + categoriaSeleccionada + "</b> no está siendo usada por ningún componente.<br><br>"
                + "Puedes eliminarla de forma segura o volver atrás.</div></html>"
            );
            btnEliminarCatDefinitivo.setText("Eliminar categoría");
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
        lblTablaTitulo.setText("Componentes usando '" + categoriaSeleccionada + "' (" + filas.size() + "):");
    }

    private void ejecutarEliminacionCategoria() {
        if (inv == null || categoriaSeleccionada == null) {
            return;
        }
        try {
            int cantidad = inv.buscarPorCategoria(categoriaSeleccionada).size();

            if (cantidad > 0) {
                int adv1 = JOptionPane.showConfirmDialog(this,
                    "¡ADVERTENCIA FUERTE!\n\n"
                    + "Estás a punto de eliminar la categoría '" + categoriaSeleccionada + "', que actualmente contiene "
                    + cantidad + " componente(s).\n\n"
                    + "Borrar una categoría con componentes en uso eliminará TODOS esos componentes del inventario.\n"
                    + "¿Deseas continuar?",
                    "¡Advertencia! Categoría con componentes",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

                if (adv1 != JOptionPane.YES_OPTION) {
                    return;
                }

                int adv2 = JOptionPane.showConfirmDialog(this,
                    "CONFIRMACIÓN FINAL E IRREVERSIBLE\n\n"
                    + "Se eliminarán permanentemente la categoría '" + categoriaSeleccionada + "' y sus "
                    + cantidad + " componente(s) registrados.\n"
                    + "Esta acción NO se puede deshacer.\n\n"
                    + "¿Estás completamente seguro de eliminar todo?",
                    "Confirmación final de eliminación",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.ERROR_MESSAGE);

                if (adv2 != JOptionPane.YES_OPTION) {
                    return;
                }

                int eliminados = inv.eliminarCategoria(categoriaSeleccionada, true);
                if (componente != null && componente.getCategoria().equalsIgnoreCase(categoriaSeleccionada)) {
                    txtCodigo.setText("");
                    limpiarFicha();
                }
                JOptionPane.showMessageDialog(this,
                    "Categoría '" + categoriaSeleccionada + "' eliminada junto con " + eliminados + " componente(s).");
            } else {
                int confirmar = JOptionPane.showConfirmDialog(this,
                    "¿Está seguro de eliminar la categoría '" + categoriaSeleccionada + "'?",
                    "Confirmar eliminación de categoría",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

                if (confirmar != JOptionPane.YES_OPTION) {
                    return;
                }

                inv.eliminarCategoria(categoriaSeleccionada, false);
                JOptionPane.showMessageDialog(this,
                    "Categoría '" + categoriaSeleccionada + "' eliminada correctamente.");
            }

            categoriaSeleccionada = null;
            cargarCategoriasEnCombo();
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
        panelFichaComp = new javax.swing.JPanel();
        lblNombre = new javax.swing.JLabel();
        lblCategoria = new javax.swing.JLabel();
        lblStock = new javax.swing.JLabel();
        lblPrecio = new javax.swing.JLabel();
        lblFecha = new javax.swing.JLabel();
        lblNombreVal = new javax.swing.JLabel();
        lblCategoriaVal = new javax.swing.JLabel();
        lblStockVal = new javax.swing.JLabel();
        lblPrecioVal = new javax.swing.JLabel();
        lblFechaVal = new javax.swing.JLabel();
        lblAvisoStock = new javax.swing.JLabel();
        btnEliminarComp = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();
        panelTabCategoria = new javax.swing.JPanel();
        panelCatSeleccion = new javax.swing.JPanel();
        cbCategoria = new javax.swing.JComboBox<>();
        panelInfoCat = new javax.swing.JPanel();
        lblCatNombre = new javax.swing.JLabel();
        lblCatUso = new javax.swing.JLabel();
        lblCatNombreVal = new javax.swing.JLabel();
        lblCatUsoVal = new javax.swing.JLabel();
        lblCatEstado = new javax.swing.JLabel();
        btnContinuarCat = new javax.swing.JButton();
        panelCatDecision = new javax.swing.JPanel();
        panelAdvertenciaCat = new javax.swing.JPanel();
        lblDecisionTitulo = new javax.swing.JLabel();
        lblDecisionResumen = new javax.swing.JLabel();
        btnEliminarCatDefinitivo = new javax.swing.JButton();
        btnVerComponentesCat = new javax.swing.JButton();
        btnAtrasSeleccion = new javax.swing.JButton();
        panelCatTabla = new javax.swing.JPanel();
        lblTablaTitulo = new javax.swing.JLabel();
        jScrollPaneCat = new javax.swing.JScrollPane();
        tablaCompCategoria = new javax.swing.JTable();
        btnAtrasDecision = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        txtCodigo.setBorder(javax.swing.BorderFactory.createTitledBorder("Código del componente"));

        btnBuscarComp.setText("Ver ficha");
        btnBuscarComp.addActionListener(this::btnBuscarCompActionPerformed);

        panelFichaComp.setBorder(javax.swing.BorderFactory.createTitledBorder("Ficha del componente a eliminar"));

        lblNombre.setText("Nombre:");

        lblCategoria.setText("Categoría:");

        lblStock.setText("Stock actual:");

        lblPrecio.setText("Precio:");

        lblFecha.setText("Fecha de inserción:");

        lblNombreVal.setText("-");

        lblCategoriaVal.setText("-");

        lblStockVal.setText("-");

        lblPrecioVal.setText("-");

        lblFechaVal.setText("-");

        javax.swing.GroupLayout panelFichaCompLayout = new javax.swing.GroupLayout(panelFichaComp);
        panelFichaComp.setLayout(panelFichaCompLayout);
        panelFichaCompLayout.setHorizontalGroup(
            panelFichaCompLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFichaCompLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelFichaCompLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNombre)
                    .addComponent(lblCategoria)
                    .addComponent(lblStock)
                    .addComponent(lblPrecio)
                    .addComponent(lblFecha))
                .addGap(32, 32, 32)
                .addGroup(panelFichaCompLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblFechaVal)
                    .addComponent(lblPrecioVal)
                    .addComponent(lblStockVal)
                    .addComponent(lblCategoriaVal)
                    .addComponent(lblNombreVal))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelFichaCompLayout.setVerticalGroup(
            panelFichaCompLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFichaCompLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelFichaCompLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNombre)
                    .addComponent(lblNombreVal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelFichaCompLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCategoria)
                    .addComponent(lblCategoriaVal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelFichaCompLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStock)
                    .addComponent(lblStockVal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelFichaCompLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPrecio)
                    .addComponent(lblPrecioVal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelFichaCompLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFecha)
                    .addComponent(lblFechaVal))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblAvisoStock.setBackground(new java.awt.Color(251, 229, 214));
        lblAvisoStock.setForeground(new java.awt.Color(192, 0, 0));
        lblAvisoStock.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAvisoStock.setText("-");
        lblAvisoStock.setOpaque(true);

        btnEliminarComp.setText("Eliminar componente");
        btnEliminarComp.addActionListener(this::btnEliminarCompActionPerformed);

        btnCerrar.setText("Cerrar");
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);

        javax.swing.GroupLayout panelTabComponenteLayout = new javax.swing.GroupLayout(panelTabComponente);
        panelTabComponente.setLayout(panelTabComponenteLayout);
        panelTabComponenteLayout.setHorizontalGroup(
            panelTabComponenteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabComponenteLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelTabComponenteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelFichaComp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblAvisoStock, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelTabComponenteLayout.createSequentialGroup()
                        .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnBuscarComp)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(panelTabComponenteLayout.createSequentialGroup()
                        .addComponent(btnEliminarComp)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 214, Short.MAX_VALUE)
                        .addComponent(btnCerrar)))
                .addContainerGap())
        );
        panelTabComponenteLayout.setVerticalGroup(
            panelTabComponenteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabComponenteLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelTabComponenteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnBuscarComp, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelFichaComp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblAvisoStock, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 43, Short.MAX_VALUE)
                .addGroup(panelTabComponenteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEliminarComp)
                    .addComponent(btnCerrar))
                .addContainerGap())
        );

        jTabbedPane1.addTab("Eliminar componente", panelTabComponente);

        panelTabCategoria.setLayout(new java.awt.CardLayout());

        cbCategoria.setBorder(javax.swing.BorderFactory.createTitledBorder("Seleccione una categoría"));
        cbCategoria.addActionListener(this::cbCategoriaActionPerformed);

        panelInfoCat.setBorder(javax.swing.BorderFactory.createTitledBorder("Resumen de la categoría seleccionada"));

        lblCatNombre.setText("Categoría:");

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
                .addContainerGap(14, Short.MAX_VALUE))
        );

        btnContinuarCat.setText("Continuar");
        btnContinuarCat.addActionListener(this::btnContinuarCatActionPerformed);

        javax.swing.GroupLayout panelCatSeleccionLayout = new javax.swing.GroupLayout(panelCatSeleccion);
        panelCatSeleccion.setLayout(panelCatSeleccionLayout);
        panelCatSeleccionLayout.setHorizontalGroup(
            panelCatSeleccionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCatSeleccionLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelCatSeleccionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbCategoria, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelInfoCat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCatSeleccionLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnContinuarCat, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        panelCatSeleccionLayout.setVerticalGroup(
            panelCatSeleccionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCatSeleccionLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelInfoCat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 94, Short.MAX_VALUE)
                .addComponent(btnContinuarCat)
                .addContainerGap())
        );

        panelTabCategoria.add(panelCatSeleccion, "SELECCION");

        panelAdvertenciaCat.setBorder(javax.swing.BorderFactory.createTitledBorder("Decisión de eliminación"));

        lblDecisionTitulo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDecisionTitulo.setText("Categoría seleccionada: -");

        lblDecisionResumen.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        lblDecisionResumen.setText("-");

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
                .addComponent(lblDecisionResumen, javax.swing.GroupLayout.DEFAULT_SIZE, 175, Short.MAX_VALUE)
                .addContainerGap())
        );

        btnEliminarCatDefinitivo.setText("Eliminar categoría y componentes");
        btnEliminarCatDefinitivo.addActionListener(this::btnEliminarCatDefinitivoActionPerformed);

        btnVerComponentesCat.setText("Ver componentes");
        btnVerComponentesCat.addActionListener(this::btnVerComponentesCatActionPerformed);

        btnAtrasSeleccion.setText("Atrás");
        btnAtrasSeleccion.addActionListener(this::btnAtrasSeleccionActionPerformed);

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
                        .addComponent(btnEliminarCatDefinitivo)))
                .addContainerGap())
        );
        panelCatDecisionLayout.setVerticalGroup(
            panelCatDecisionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCatDecisionLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelAdvertenciaCat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(panelCatDecisionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEliminarCatDefinitivo)
                    .addComponent(btnVerComponentesCat)
                    .addComponent(btnAtrasSeleccion))
                .addContainerGap())
        );

        panelTabCategoria.add(panelCatDecision, "DECISION");

        lblTablaTitulo.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTablaTitulo.setText("Componentes usando esta categoría:");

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
                .addComponent(jScrollPaneCat, javax.swing.GroupLayout.DEFAULT_SIZE, 224, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnAtrasDecision)
                .addContainerGap())
        );

        panelTabCategoria.add(panelCatTabla, "TABLA");

        jTabbedPane1.addTab("Eliminar categoría", panelTabCategoria);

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
        cargarFicha();
    }//GEN-LAST:event_btnBuscarCompActionPerformed

    private void btnEliminarCompActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarCompActionPerformed
        eliminarComponenteSeleccionado();
    }//GEN-LAST:event_btnEliminarCompActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    private void cbCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbCategoriaActionPerformed
        actualizarInfoCategoria();
    }//GEN-LAST:event_cbCategoriaActionPerformed

    private void btnContinuarCatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnContinuarCatActionPerformed
        if (inv == null || cbCategoria.getSelectedItem() == null) {
            return;
        }
        if (inv.getCategoria().size() <= 1) {
            JOptionPane.showMessageDialog(this,
                "No se puede eliminar la última categoría del sistema.",
                "Eliminar categoría", JOptionPane.WARNING_MESSAGE);
            return;
        }
        categoriaSeleccionada = cbCategoria.getSelectedItem().toString();
        prepararDecisionCategoria();
        mostrarTarjetaCategoria(CARD_DECISION);
    }//GEN-LAST:event_btnContinuarCatActionPerformed

    private void btnEliminarCatDefinitivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarCatDefinitivoActionPerformed
        ejecutarEliminacionCategoria();
    }//GEN-LAST:event_btnEliminarCatDefinitivoActionPerformed

    private void btnVerComponentesCatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerComponentesCatActionPerformed
        cargarTablaComponentesCategoria();
        mostrarTarjetaCategoria(CARD_TABLA);
    }//GEN-LAST:event_btnVerComponentesCatActionPerformed

    private void btnAtrasSeleccionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAtrasSeleccionActionPerformed
        actualizarInfoCategoria();
        mostrarTarjetaCategoria(CARD_SELECCION);
    }//GEN-LAST:event_btnAtrasSeleccionActionPerformed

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
                MenuEliminar dialog = new MenuEliminar(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton btnContinuarCat;
    private javax.swing.JButton btnEliminarCatDefinitivo;
    private javax.swing.JButton btnEliminarComp;
    private javax.swing.JButton btnVerComponentesCat;
    private javax.swing.JComboBox<String> cbCategoria;
    private javax.swing.JScrollPane jScrollPaneCat;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblAvisoStock;
    private javax.swing.JLabel lblCatEstado;
    private javax.swing.JLabel lblCatNombre;
    private javax.swing.JLabel lblCatNombreVal;
    private javax.swing.JLabel lblCatUso;
    private javax.swing.JLabel lblCatUsoVal;
    private javax.swing.JLabel lblCategoria;
    private javax.swing.JLabel lblCategoriaVal;
    private javax.swing.JLabel lblDecisionResumen;
    private javax.swing.JLabel lblDecisionTitulo;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblFechaVal;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblNombreVal;
    private javax.swing.JLabel lblPrecio;
    private javax.swing.JLabel lblPrecioVal;
    private javax.swing.JLabel lblStock;
    private javax.swing.JLabel lblStockVal;
    private javax.swing.JLabel lblTablaTitulo;
    private javax.swing.JPanel panelAdvertenciaCat;
    private javax.swing.JPanel panelCatDecision;
    private javax.swing.JPanel panelCatSeleccion;
    private javax.swing.JPanel panelCatTabla;
    private javax.swing.JPanel panelFichaComp;
    private javax.swing.JPanel panelInfoCat;
    private javax.swing.JPanel panelTabCategoria;
    private javax.swing.JPanel panelTabComponente;
    private javax.swing.JTable tablaCompCategoria;
    private javax.swing.JTextField txtCodigo;
    // End of variables declaration//GEN-END:variables
}
