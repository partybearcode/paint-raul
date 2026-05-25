package paintmvc.vista;

import paintmvc.controlador.ControladorPaint;
import paintmvc.modelo.DibujoRegistro;
import paintmvc.modelo.TipoFigura;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JColorChooser;
import javax.swing.JFileChooser;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.ListCellRenderer;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;

/**
 * JFrame Form editable desde NetBeans.
 *
 * IMPORTANTE:
 * - La interfaz visual está en FrmPaint.form.
 * - Abre este archivo en NetBeans y pulsa la pestaña Design/Diseño.
 * - No edites a mano initComponents(); NetBeans lo regenera automáticamente.
 * - El lienzo real se coloca dentro del JScrollPane scrLienzo desde el constructor.
 */
public class FrmPaint extends javax.swing.JFrame {

    private final DefaultListModel<DibujoRegistro> modeloLista = new DefaultListModel<>();
    private LienzoPanel lienzo;
    private Color colorTrazo = Color.BLACK;
    private Color colorRelleno = new Color(255, 200, 80);

    private static final Color UI_FONDO = new Color(245, 247, 251);
    private static final Color UI_CARD = Color.WHITE;
    private static final Color UI_BORDE = new Color(222, 226, 235);
    private static final Color UI_TEXTO = new Color(31, 41, 55);
    private static final Color UI_TEXTO_SUAVE = new Color(107, 114, 128);
    private static final Color UI_PRIMARIO = new Color(37, 99, 235);
    private static final Color UI_PRIMARIO_HOVER = new Color(29, 78, 216);
    private static final Color UI_ACCION = new Color(243, 244, 246);
    private static final Color UI_ACCION_HOVER = new Color(229, 231, 235);
    private static final Color UI_PELIGRO = new Color(220, 38, 38);
    private static final Font UI_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font UI_FONT_BOLD = new Font("Segoe UI Semibold", Font.BOLD, 13);

    public FrmPaint() {
        initComponents();
        aplicarEstiloModerno();
        inicializarPersonalizado();
        setLocationRelativeTo(null);
    }

    /**
     * Estética moderna aplicada fuera de initComponents para que el JFrame Form
     * siga siendo editable desde el diseñador visual de NetBeans.
     */
    private void aplicarEstiloModerno() {
        getContentPane().setBackground(UI_FONDO);
        setTitle("Paint MVC · Editor Swing/SVG");

        configurarMenuModerno();

        pnlSuperior.setBackground(UI_FONDO);
        pnlSuperior.setBorder(new EmptyBorder(12, 14, 6, 14));

        tbPrincipal.setOpaque(false);
        tbPrincipal.setBorder(new EmptyBorder(0, 0, 8, 0));
        tbPrincipal.setFloatable(false);

        botonPrimario(btnNuevo, "+  Nuevo");
        botonSecundario(btnAbrirSvg, "Abrir SVG");
        botonPrimario(btnGuardar, "Guardar BD");
        botonSecundario(btnActualizar, "Actualizar");
        botonSecundario(btnCargar, "Cargar");
        botonPeligro(btnBorrar, "Borrar BD");
        botonPrimario(btnSvg, "Exportar SVG");

        aplicarCard(pnlHerramientas, "Herramientas de dibujo");
        pnlHerramientas.setBackground(UI_CARD);
        pnlHerramientas.setBorder(cardBorder("Herramientas de dibujo"));

        estiloEtiqueta(lblFigura, true);
        estiloEtiqueta(lblLados, true);


        estiloCombo(cmbHerramienta);
        estiloCheck(chkRelleno);
        estiloSlider(sldLados);
        botonSecundario(btnTrazo, "Trazo");
        botonSecundario(btnRelleno, "Relleno");
        estiloMuestraColor(pnlMuestraTrazo);
        estiloMuestraColor(pnlMuestraRelleno);

        scrLienzo.setBorder(cardBorder("Lienzo blanco"));
        scrLienzo.getViewport().setBackground(UI_FONDO);
        scrLienzo.setBackground(UI_FONDO);

        aplicarCard(pnlLateral, "Dibujos guardados");
        pnlLateral.setBackground(UI_CARD);
        pnlLateral.setPreferredSize(new Dimension(320, 600));

        pnlDatosDibujo.setOpaque(false);
        lblNombre.setText("Nombre del dibujo");
        lblLista.setText("Biblioteca de dibujos");
        estiloEtiqueta(lblNombre, true);
        estiloEtiqueta(lblLista, true);
        estiloCampoTexto(txtNombre);

        scrDibujos.setBorder(new LineBorder(UI_BORDE, 1, true));
        scrDibujos.getViewport().setBackground(UI_CARD);
        lstDibujos.setBackground(UI_CARD);
        lstDibujos.setSelectionBackground(new Color(219, 234, 254));
        lstDibujos.setSelectionForeground(UI_TEXTO);
        lstDibujos.setFixedCellHeight(62);
        lstDibujos.setCellRenderer(new DibujoRenderer());

        pnlEstado.setBackground(new Color(15, 23, 42));
        pnlEstado.setBorder(new EmptyBorder(6, 14, 6, 14));
        lblEstado.setFont(UI_FONT);
        lblEstado.setForeground(Color.WHITE);

        getRootPane().setBorder(new EmptyBorder(0, 0, 0, 0));
    }

    private void configurarMenuModerno() {
        mnbPrincipal.setBackground(UI_CARD);
        mnbPrincipal.setBorder(new EmptyBorder(4, 8, 4, 8));
        menuArchivo.setText("Archivo");
        menuDibujo.setText("Dibujo");
        menuAyuda.setText("Ayuda");
        for (javax.swing.JMenu menu : new javax.swing.JMenu[]{menuArchivo, menuDibujo, menuAyuda}) {
            menu.setFont(UI_FONT_BOLD);
            menu.setForeground(UI_TEXTO);
        }
        for (javax.swing.JMenuItem item : new javax.swing.JMenuItem[]{
                mniNuevo, mniAbrirSvg, mniGuardar, mniActualizar, mniExportarSvg, mniSalir,
                mniCargar, mniBorrarBD, mniLimpiar, mniAcerca}) {
            item.setFont(UI_FONT);
        }
    }

    private void aplicarCard(javax.swing.JComponent c, String titulo) {
        c.setOpaque(true);
        c.setBackground(UI_CARD);
        c.setBorder(cardBorder(titulo));
    }

    private Border cardBorder(String titulo) {
        TitledBorder title = new TitledBorder(new LineBorder(UI_BORDE, 1, true), titulo);
        title.setTitleFont(UI_FONT_BOLD);
        title.setTitleColor(UI_TEXTO);
        return new CompoundBorder(title, new EmptyBorder(10, 10, 10, 10));
    }

    private void estiloEtiqueta(javax.swing.JLabel label, boolean bold) {
        label.setFont(bold ? UI_FONT_BOLD : UI_FONT);
        label.setForeground(UI_TEXTO);
    }

    private void estiloCampoTexto(javax.swing.JTextField txt) {
        txt.setFont(UI_FONT);
        txt.setForeground(UI_TEXTO);
        txt.setBackground(Color.WHITE);
        txt.setBorder(new CompoundBorder(new LineBorder(UI_BORDE, 1, true), new EmptyBorder(8, 10, 8, 10)));
    }

    private void estiloCombo(javax.swing.JComboBox combo) {
        combo.setFont(UI_FONT);
        combo.setBackground(Color.WHITE);
        combo.setForeground(UI_TEXTO);
        combo.setBorder(new LineBorder(UI_BORDE, 1, true));
        combo.setPreferredSize(new Dimension(190, 34));
    }

    private void estiloCheck(javax.swing.JCheckBox check) {
        check.setFont(UI_FONT);
        check.setForeground(UI_TEXTO);
        check.setOpaque(false);
    }

    private void estiloSlider(javax.swing.JSlider slider) {
        slider.setOpaque(false);
        slider.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        slider.setForeground(UI_TEXTO_SUAVE);
    }

    private void estiloMuestraColor(javax.swing.JPanel panel) {
        panel.setBorder(new LineBorder(UI_BORDE, 2, true));
        panel.setPreferredSize(new Dimension(34, 28));
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void botonPrimario(javax.swing.JButton b, String texto) {
        configurarBoton(b, texto, UI_PRIMARIO, UI_PRIMARIO_HOVER, Color.WHITE);
    }

    private void botonSecundario(javax.swing.JButton b, String texto) {
        configurarBoton(b, texto, UI_ACCION, UI_ACCION_HOVER, UI_TEXTO);
    }

    private void botonPeligro(javax.swing.JButton b, String texto) {
        configurarBoton(b, texto, UI_PELIGRO, new Color(185, 28, 28), Color.WHITE);
    }

    private void configurarBoton(javax.swing.JButton b, String texto, Color normal, Color hover, Color foreground) {
        b.setText(texto);
        b.setFont(UI_FONT_BOLD);
        b.setForeground(foreground);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        b.setUI(new RoundedButtonUI(normal, hover, foreground));
    }

    private static class RoundedButtonUI extends BasicButtonUI {
        private final Color normal;
        private final Color hover;
        private final Color foreground;

        RoundedButtonUI(Color normal, Color hover, Color foreground) {
            this.normal = normal;
            this.hover = hover;
            this.foreground = foreground;
        }

        @Override
        public void paint(Graphics g, javax.swing.JComponent c) {
            javax.swing.AbstractButton b = (javax.swing.AbstractButton) c;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = b.getModel().isPressed() ? normal.darker() : (b.getModel().isRollover() ? hover : normal);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 18, 18);
            g2.dispose();
            b.setForeground(foreground);
            super.paint(g, c);
        }
    }

    private static class DibujoRenderer extends javax.swing.JPanel implements ListCellRenderer<DibujoRegistro> {
        private final javax.swing.JLabel lblTitulo = new javax.swing.JLabel();
        private final javax.swing.JLabel lblDetalle = new javax.swing.JLabel();

        DibujoRenderer() {
            setLayout(new java.awt.BorderLayout(4, 2));
            setBorder(new EmptyBorder(8, 10, 8, 10));
            lblTitulo.setFont(UI_FONT_BOLD);
            lblDetalle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            add(lblTitulo, java.awt.BorderLayout.CENTER);
            add(lblDetalle, java.awt.BorderLayout.SOUTH);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends DibujoRegistro> list, DibujoRegistro value, int index, boolean isSelected, boolean cellHasFocus) {
            String nombre = value == null ? "Sin nombre" : value.getNombre();
            int id = value == null ? 0 : value.getId();
            lblTitulo.setText(nombre);
            lblDetalle.setText("ID " + id + " · doble clic para cargar");
            lblTitulo.setForeground(UI_TEXTO);
            lblDetalle.setForeground(UI_TEXTO_SUAVE);
            setBackground(isSelected ? new Color(219, 234, 254) : UI_CARD);
            return this;
        }
    }

    /**
     * Código personal fuera de la zona generada por NetBeans.
     */
    private void inicializarPersonalizado() {
        lienzo = new LienzoPanel();
        scrLienzo.setViewportView(lienzo);

        lstDibujos.setModel(modeloLista);
        cmbHerramienta.setModel(new DefaultComboBoxModel<>(TipoFigura.values()));

        sldLados.setMajorTickSpacing(1);
        sldLados.setPaintTicks(true);
        sldLados.setPaintLabels(true);
        sldLados.setSnapToTicks(true);

        configurarAtajos();
        configurarToolTips();

        cmbHerramienta.addActionListener(e -> {
            TipoFigura tipo = (TipoFigura) cmbHerramienta.getSelectedItem();
            lienzo.setHerramienta(tipo);
            actualizarEstado("Herramienta activa: " + tipo);
        });

        chkRelleno.addActionListener(e -> {
            lienzo.setRellena(chkRelleno.isSelected());
            actualizarEstado(chkRelleno.isSelected() ? "Relleno activado." : "Relleno desactivado.");
        });

        sldLados.addChangeListener(e -> {
            lblLados.setText("Lados: " + sldLados.getValue());
            lienzo.setLadosRegular(sldLados.getValue());
        });

        btnTrazo.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Color de trazo", colorTrazo);
            if (c != null) {
                colorTrazo = c;
                lienzo.setColorTrazo(c);
                pnlMuestraTrazo.setBackground(c);
                actualizarEstado("Color de trazo actualizado.");
            }
        });

        btnRelleno.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Color de relleno", colorRelleno);
            if (c != null) {
                colorRelleno = c;
                lienzo.setColorRelleno(c);
                pnlMuestraRelleno.setBackground(c);
                actualizarEstado("Color de relleno actualizado.");
            }
        });

        mniAcerca.addActionListener(e -> informar("Paint MVC - Swing + SGBDR + SVG\n"
                + "Interfaz moderna editable como JFrame Form en NetBeans.\n"
                + "Dibuja puntos, rectas, circunferencias y polígonos.\n"
                + "Puedes guardar en BD, exportar SVG y abrir SVG para seguir pintando."));
    }

    private void configurarAtajos() {
        mniNuevo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, KeyEvent.CTRL_DOWN_MASK));
        mniAbrirSvg.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK));
        mniGuardar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
        mniExportarSvg.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, KeyEvent.CTRL_DOWN_MASK));
        mniSalir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK));
    }

    private void configurarToolTips() {
        btnNuevo.setToolTipText("Borra el lienzo actual y empieza desde cero");
        btnAbrirSvg.setToolTipText("Abre un SVG compatible para continuar pintando encima");
        btnGuardar.setToolTipText("Guarda el dibujo actual como un dibujo nuevo en la BD");
        btnActualizar.setToolTipText("Actualiza el dibujo seleccionado con el contenido del lienzo");
        btnCargar.setToolTipText("Carga el dibujo seleccionado de la BD");
        btnBorrar.setToolTipText("Borra de la BD el dibujo seleccionado");
        btnSvg.setToolTipText("Exporta el lienzo actual a SVG");
        cmbHerramienta.setToolTipText("Selecciona la figura que quieres dibujar");
        sldLados.setToolTipText("Número de lados del polígono regular, sin escribir con teclado");
        lstDibujos.setToolTipText("Doble clic para cargar un dibujo guardado");
    }

    public void setControlador(ControladorPaint c) {
        btnNuevo.addActionListener(c::nuevo);
        btnAbrirSvg.addActionListener(c::abrirSvg);
        btnGuardar.addActionListener(c::guardar);
        btnActualizar.addActionListener(c::actualizar);
        btnCargar.addActionListener(c::cargar);
        btnBorrar.addActionListener(c::borrar);
        btnSvg.addActionListener(c::exportarSvg);

        mniNuevo.addActionListener(c::nuevo);
        mniAbrirSvg.addActionListener(c::abrirSvg);
        mniGuardar.addActionListener(c::guardar);
        mniActualizar.addActionListener(c::actualizar);
        mniCargar.addActionListener(c::cargar);
        mniBorrarBD.addActionListener(c::borrar);
        mniLimpiar.addActionListener(c::nuevo);
        mniExportarSvg.addActionListener(c::exportarSvg);
        mniSalir.addActionListener(c::salir);

        lstDibujos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(evt)) {
                    c.cargar(new ActionEvent(lstDibujos, ActionEvent.ACTION_PERFORMED, "dobleClickCargar"));
                }
            }
        });
    }

    public LienzoPanel getLienzo() {
        return lienzo;
    }

    public String getNombreDibujo() {
        return txtNombre.getText().trim();
    }

    public DibujoRegistro getDibujoSeleccionado() {
        return (DibujoRegistro) lstDibujos.getSelectedValue();
    }

    public void setNombreDibujo(String nombre) {
        txtNombre.setText(nombre);
    }

    public void mostrarDibujos(java.util.List<DibujoRegistro> dibujos) {
        modeloLista.clear();
        dibujos.forEach(modeloLista::addElement);
    }

    public File elegirArchivoSvgGuardar() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Exportar dibujo como SVG");
        fc.setFileFilter(new FileNameExtensionFilter("Archivo SVG (*.svg)", "svg"));
        fc.setSelectedFile(new File(getNombreDibujo().replaceAll("\\s+", "_") + ".svg"));
        int op = fc.showSaveDialog(this);
        return op == JFileChooser.APPROVE_OPTION ? fc.getSelectedFile() : null;
    }

    public File elegirArchivoSvgAbrir() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Abrir SVG");
        fc.setFileFilter(new FileNameExtensionFilter("Archivo SVG (*.svg)", "svg"));
        int op = fc.showOpenDialog(this);
        return op == JFileChooser.APPROVE_OPTION ? fc.getSelectedFile() : null;
    }

    public boolean confirmar(String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public void actualizarEstado(String mensaje) {
        lblEstado.setText("  " + mensaje);
    }

    public void informar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    public void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        actualizarEstado("Error: " + ex.getMessage());
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlSuperior = new javax.swing.JPanel();
        tbPrincipal = new javax.swing.JToolBar();
        btnNuevo = new javax.swing.JButton();
        btnAbrirSvg = new javax.swing.JButton();
        sepTb1 = new javax.swing.JToolBar.Separator();
        btnGuardar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnCargar = new javax.swing.JButton();
        btnBorrar = new javax.swing.JButton();
        sepTb2 = new javax.swing.JToolBar.Separator();
        btnSvg = new javax.swing.JButton();
        pnlHerramientas = new javax.swing.JPanel();
        lblFigura = new javax.swing.JLabel();
        cmbHerramienta = new javax.swing.JComboBox();
        btnTrazo = new javax.swing.JButton();
        pnlMuestraTrazo = new javax.swing.JPanel();
        btnRelleno = new javax.swing.JButton();
        pnlMuestraRelleno = new javax.swing.JPanel();
        chkRelleno = new javax.swing.JCheckBox();
        lblLados = new javax.swing.JLabel();
        sldLados = new javax.swing.JSlider();
        scrLienzo = new javax.swing.JScrollPane();
        pnlLateral = new javax.swing.JPanel();
        pnlDatosDibujo = new javax.swing.JPanel();
        lblNombre = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        lblLista = new javax.swing.JLabel();
        scrDibujos = new javax.swing.JScrollPane();
        lstDibujos = new javax.swing.JList();
        pnlEstado = new javax.swing.JPanel();
        lblEstado = new javax.swing.JLabel();
        mnbPrincipal = new javax.swing.JMenuBar();
        menuArchivo = new javax.swing.JMenu();
        mniNuevo = new javax.swing.JMenuItem();
        mniAbrirSvg = new javax.swing.JMenuItem();
        sepArchivo1 = new javax.swing.JPopupMenu.Separator();
        mniGuardar = new javax.swing.JMenuItem();
        mniActualizar = new javax.swing.JMenuItem();
        sepArchivo2 = new javax.swing.JPopupMenu.Separator();
        mniExportarSvg = new javax.swing.JMenuItem();
        sepArchivo3 = new javax.swing.JPopupMenu.Separator();
        mniSalir = new javax.swing.JMenuItem();
        menuDibujo = new javax.swing.JMenu();
        mniCargar = new javax.swing.JMenuItem();
        mniBorrarBD = new javax.swing.JMenuItem();
        mniLimpiar = new javax.swing.JMenuItem();
        menuAyuda = new javax.swing.JMenu();
        mniAcerca = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Paint MVC · Editor Swing/SVG");
        setMinimumSize(new java.awt.Dimension(1240, 800));
        getContentPane().setLayout(new java.awt.BorderLayout(8, 8));

        pnlSuperior.setLayout(new java.awt.BorderLayout());

        tbPrincipal.setRollover(true);

        btnNuevo.setText("+  Nuevo");
        btnNuevo.setFocusable(false);
        tbPrincipal.add(btnNuevo);

        btnAbrirSvg.setText("Abrir SVG");
        btnAbrirSvg.setFocusable(false);
        tbPrincipal.add(btnAbrirSvg);
        tbPrincipal.add(sepTb1);

        btnGuardar.setText("Guardar BD");
        btnGuardar.setFocusable(false);
        tbPrincipal.add(btnGuardar);

        btnActualizar.setText("Actualizar");
        btnActualizar.setFocusable(false);
        tbPrincipal.add(btnActualizar);

        btnCargar.setText("Cargar");
        btnCargar.setFocusable(false);
        tbPrincipal.add(btnCargar);

        btnBorrar.setText("Borrar BD");
        btnBorrar.setFocusable(false);
        tbPrincipal.add(btnBorrar);
        tbPrincipal.add(sepTb2);

        btnSvg.setText("Exportar SVG");
        btnSvg.setFocusable(false);
        tbPrincipal.add(btnSvg);

        pnlSuperior.add(tbPrincipal, java.awt.BorderLayout.NORTH);

        pnlHerramientas.setBorder(javax.swing.BorderFactory.createTitledBorder("Herramientas de dibujo"));
        pnlHerramientas.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblFigura.setText("Figura:");
        pnlHerramientas.add(lblFigura);

        cmbHerramienta.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Punto", "Recta", "Circunferencia", "Polígono regular", "Polígono irregular" }));
        pnlHerramientas.add(cmbHerramienta);

        btnTrazo.setText("Trazo");
        pnlHerramientas.add(btnTrazo);

        pnlMuestraTrazo.setBackground(new java.awt.Color(0, 0, 0));
        pnlMuestraTrazo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlMuestraTrazo.setPreferredSize(new java.awt.Dimension(28, 22));
        pnlHerramientas.add(pnlMuestraTrazo);

        btnRelleno.setText("Relleno");
        pnlHerramientas.add(btnRelleno);

        pnlMuestraRelleno.setBackground(new java.awt.Color(255, 200, 80));
        pnlMuestraRelleno.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlMuestraRelleno.setPreferredSize(new java.awt.Dimension(28, 22));
        pnlHerramientas.add(pnlMuestraRelleno);

        chkRelleno.setText("Con relleno");
        pnlHerramientas.add(chkRelleno);

        lblLados.setText("Lados: 5");
        pnlHerramientas.add(lblLados);

        sldLados.setMaximum(12);
        sldLados.setMinimum(3);
        sldLados.setValue(5);
        sldLados.setPreferredSize(new java.awt.Dimension(180, 45));
        pnlHerramientas.add(sldLados);

        pnlSuperior.add(pnlHerramientas, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlSuperior, java.awt.BorderLayout.NORTH);

        scrLienzo.setBorder(javax.swing.BorderFactory.createTitledBorder("Lienzo blanco"));
        scrLienzo.setPreferredSize(new java.awt.Dimension(900, 600));
        getContentPane().add(scrLienzo, java.awt.BorderLayout.CENTER);

        pnlLateral.setBorder(javax.swing.BorderFactory.createTitledBorder("Dibujo y base de datos"));
        pnlLateral.setPreferredSize(new java.awt.Dimension(290, 600));
        pnlLateral.setLayout(new java.awt.BorderLayout(6, 6));

        pnlDatosDibujo.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 6, 6, 6));
        pnlDatosDibujo.setLayout(new java.awt.GridLayout(0, 1, 4, 4));

        lblNombre.setText("Nombre del dibujo");
        pnlDatosDibujo.add(lblNombre);

        txtNombre.setText("Mi dibujo");
        pnlDatosDibujo.add(txtNombre);

        lblLista.setText("Biblioteca de dibujos");
        pnlDatosDibujo.add(lblLista);

        pnlLateral.add(pnlDatosDibujo, java.awt.BorderLayout.NORTH);

        scrDibujos.setViewportView(lstDibujos);

        pnlLateral.add(scrDibujos, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlLateral, java.awt.BorderLayout.EAST);

        pnlEstado.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlEstado.setLayout(new java.awt.BorderLayout());

        lblEstado.setText("  Listo.");
        pnlEstado.add(lblEstado, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlEstado, java.awt.BorderLayout.SOUTH);

        menuArchivo.setText("Archivo");

        mniNuevo.setText("Nuevo lienzo");
        menuArchivo.add(mniNuevo);

        mniAbrirSvg.setText("Abrir SVG...");
        menuArchivo.add(mniAbrirSvg);
        menuArchivo.add(sepArchivo1);

        mniGuardar.setText("Guardar en BD");
        menuArchivo.add(mniGuardar);

        mniActualizar.setText("Actualizar seleccionado");
        menuArchivo.add(mniActualizar);
        menuArchivo.add(sepArchivo2);

        mniExportarSvg.setText("Exportar SVG...");
        menuArchivo.add(mniExportarSvg);
        menuArchivo.add(sepArchivo3);

        mniSalir.setText("Salir");
        menuArchivo.add(mniSalir);

        mnbPrincipal.add(menuArchivo);

        menuDibujo.setText("Dibujo");

        mniCargar.setText("Cargar seleccionado");
        menuDibujo.add(mniCargar);

        mniBorrarBD.setText("Borrar seleccionado de BD");
        menuDibujo.add(mniBorrarBD);

        mniLimpiar.setText("Borrar lienzo e iniciar desde cero");
        menuDibujo.add(mniLimpiar);

        mnbPrincipal.add(menuDibujo);

        menuAyuda.setText("Ayuda");

        mniAcerca.setText("Acerca de");
        menuAyuda.add(mniAcerca);

        mnbPrincipal.add(menuAyuda);

        setJMenuBar(mnbPrincipal);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAbrirSvg;
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnBorrar;
    private javax.swing.JButton btnCargar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JButton btnRelleno;
    private javax.swing.JButton btnSvg;
    private javax.swing.JButton btnTrazo;
    private javax.swing.JCheckBox chkRelleno;
    private javax.swing.JComboBox cmbHerramienta;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblFigura;
    private javax.swing.JLabel lblLados;
    private javax.swing.JLabel lblLista;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JList lstDibujos;
    private javax.swing.JMenu menuArchivo;
    private javax.swing.JMenu menuAyuda;
    private javax.swing.JMenu menuDibujo;
    private javax.swing.JMenuBar mnbPrincipal;
    private javax.swing.JMenuItem mniAbrirSvg;
    private javax.swing.JMenuItem mniAcerca;
    private javax.swing.JMenuItem mniActualizar;
    private javax.swing.JMenuItem mniBorrarBD;
    private javax.swing.JMenuItem mniCargar;
    private javax.swing.JMenuItem mniExportarSvg;
    private javax.swing.JMenuItem mniGuardar;
    private javax.swing.JMenuItem mniLimpiar;
    private javax.swing.JMenuItem mniNuevo;
    private javax.swing.JMenuItem mniSalir;
    private javax.swing.JPanel pnlDatosDibujo;
    private javax.swing.JPanel pnlEstado;
    private javax.swing.JPanel pnlHerramientas;
    private javax.swing.JPanel pnlLateral;
    private javax.swing.JPanel pnlMuestraRelleno;
    private javax.swing.JPanel pnlMuestraTrazo;
    private javax.swing.JPanel pnlSuperior;
    private javax.swing.JScrollPane scrDibujos;
    private javax.swing.JScrollPane scrLienzo;
    private javax.swing.JPopupMenu.Separator sepArchivo1;
    private javax.swing.JPopupMenu.Separator sepArchivo2;
    private javax.swing.JPopupMenu.Separator sepArchivo3;
    private javax.swing.JToolBar.Separator sepTb1;
    private javax.swing.JToolBar.Separator sepTb2;
    private javax.swing.JSlider sldLados;
    private javax.swing.JToolBar tbPrincipal;
    private javax.swing.JTextField txtNombre;
    // End of variables declaration//GEN-END:variables
}
