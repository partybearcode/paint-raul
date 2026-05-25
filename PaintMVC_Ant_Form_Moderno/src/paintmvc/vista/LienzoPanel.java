package paintmvc.vista;

import paintmvc.modelo.*;
import paintmvc.util.Geometria;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Panel donde se dibujan las figuras.
 *
 * Esta clase representa el lienzo blanco de la aplicación.
 * Detecta clics del ratón, crea figuras y las pinta en pantalla.
 */
public class LienzoPanel extends JPanel {

    // Figuras que actualmente están dibujadas en el lienzo.
    private final List<Figura> figuras = new ArrayList<>();

    // Herramienta seleccionada: punto, recta, circunferencia, etc.
    private TipoFigura herramienta = TipoFigura.PUNTO;

    // Colores actuales elegidos por el usuario.
    private Color colorTrazo = Color.BLACK;
    private Color colorRelleno = new Color(255, 200, 80);

    // Indica si las figuras cerradas se rellenan o solo tienen borde.
    private boolean rellena = false;

    // Número de lados para el polígono regular.
    private int ladosRegular = 5;

    // Guarda el primer clic en figuras que necesitan dos clics.
    private Point primerClick = null;

    // Posición actual del ratón, usada para la vista previa.
    private Point puntoActual = null;

    // Vértices temporales mientras se dibuja un polígono irregular.
    private final List<Point> verticesIrregular = new ArrayList<>();

    // Orden en el que se pintan las figuras.
    private int orden = 1;

    public LienzoPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(1000, 680));
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        setFocusable(true);
        setToolTipText("Clic izquierdo para dibujar. Doble clic o botón derecho para cerrar polígonos irregulares." + "Esc para cancelar.");

        /*
         * MouseAdapter permite controlar tanto clics como movimiento del ratón
         * sin tener que implementar métodos que no necesitamos.
         */
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                gestionarMouse(e);
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                puntoActual = e.getPoint();
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                puntoActual = e.getPoint();
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                puntoActual = null;
                repaint();
            }
        };

        addMouseListener(ma);
        addMouseMotionListener(ma);

        /*
         * Permite cancelar la figura que se está trazando pulsando Escape.
         */
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelar");
        getActionMap().put("cancelar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelarTrazadoActual();
            }
        });
    }

    /**
     * Decide qué hacer cuando el usuario hace clic en el lienzo,
     * dependiendo de la herramienta seleccionada.
     */
    private void gestionarMouse(MouseEvent e) {
        Point p = e.getPoint();
        puntoActual = p;

        /*
         * En polígonos irregulares, doble clic o clic derecho
         * significa cerrar el polígono.
         */
        if (herramienta == TipoFigura.POLIGONO_IRREGULAR
                && (SwingUtilities.isRightMouseButton(e) || e.getClickCount() == 2)) {
            finalizarPoligonoIrregular();
            return;
        }

        // Solo dibujamos con clic izquierdo.
        if (!SwingUtilities.isLeftMouseButton(e)) return;

        switch (herramienta) {
            case PUNTO -> agregarFigura(new PuntoFigura(p.x, p.y, colorTrazo));

            case RECTA -> {
                if (primerClick == null) {
                    primerClick = p;
                } else {
                    agregarFigura(new RectaFigura(primerClick.x, primerClick.y, p.x, p.y, colorTrazo));
                    primerClick = null;
                }
            }

            case CIRCUNFERENCIA -> {
                if (primerClick == null) {
                    primerClick = p;
                } else {
                    int radio = Geometria.distancia(primerClick, p);
                    agregarFigura(new CircunferenciaFigura(
                            primerClick.x, primerClick.y,
                            radio,
                            colorTrazo, colorRelleno, rellena
                    ));
                    primerClick = null;
                }
            }

            case POLIGONO_REGULAR -> {
                if (primerClick == null) {
                    primerClick = p;
                } else {
                    List<Point> vs = Geometria.poligonoRegular(primerClick, p, ladosRegular);
                    agregarFigura(new PoligonoFigura(vs, true, colorTrazo, colorRelleno, rellena));
                    primerClick = null;
                }
            }

            case POLIGONO_IRREGULAR -> agregarVerticeIrregular(p);
        }

        repaint();
    }

    /**
     * Añade un vértice al polígono irregular si no provoca cruces.
     */
    private void agregarVerticeIrregular(Point p) {
        if (Geometria.puedeAgregarVertice(verticesIrregular, p)) {
            verticesIrregular.add(p);
        } else {
            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(this, "Ese lado cruzaría otro lado del polígono.");
        }
    }

    /**
     * Cierra el polígono irregular y lo convierte en una figura definitiva.
     */
    private void finalizarPoligonoIrregular() {
        if (verticesIrregular.size() < 3) {
            JOptionPane.showMessageDialog(this, "Un polígono irregular necesita al menos 3 vértices.");
            return;
        }

        if (!Geometria.puedeCerrarPoligono(verticesIrregular)) {
            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(this, "No se puede cerrar: el último lado cruzaría otro lado.");
            return;
        }

        agregarFigura(new PoligonoFigura(verticesIrregular, false, colorTrazo, colorRelleno, rellena));
        verticesIrregular.clear();
        repaint();
    }

    /**
     * Añade una figura al lienzo y le asigna su orden de pintado.
     */
    private void agregarFigura(Figura f) {
        f.setOrden(orden++);
        figuras.add(f);
    }

    /**
     * Método de Swing encargado de repintar el lienzo.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        // Suaviza los bordes de las figuras.
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Se pintan en orden para respetar qué figura va encima de otra.
        figuras.stream()
                .sorted(Comparator.comparingInt(Figura::getOrden))
                .forEach(f -> f.dibujar(g2));

        // Dibuja guías temporales mientras el usuario está trazando.
        dibujarVistaPrevia(g2);

        g2.dispose();
    }

    /**
     * Dibuja la vista previa de la figura que todavía no se ha terminado.
     */
    private void dibujarVistaPrevia(Graphics2D g2) {
        Stroke originalStroke = g2.getStroke();
        Color originalColor = g2.getColor();

        g2.setColor(new Color(120, 120, 120));
        g2.setStroke(new BasicStroke(
                1.5f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND,
                8f,
                new float[]{6f, 6f},
                0f
        ));

        if (primerClick != null) {
            g2.fillOval(primerClick.x - 4, primerClick.y - 4, 8, 8);

            if (puntoActual != null) {
                switch (herramienta) {
                    case RECTA -> g2.drawLine(primerClick.x, primerClick.y, puntoActual.x, puntoActual.y);

                    case CIRCUNFERENCIA -> {
                        int radio = Geometria.distancia(primerClick, puntoActual);
                        g2.drawOval(primerClick.x - radio, primerClick.y - radio, radio * 2, radio * 2);
                    }

                    case POLIGONO_REGULAR -> {
                        List<Point> vs = Geometria.poligonoRegular(primerClick, puntoActual, ladosRegular);
                        int[] xs = vs.stream().mapToInt(p -> p.x).toArray();
                        int[] ys = vs.stream().mapToInt(p -> p.y).toArray();
                        g2.drawPolygon(xs, ys, vs.size());
                    }

                    default -> {
                    }
                }
            }
        }

        // Vista previa del polígono irregular mientras se van marcando vértices.
        if (!verticesIrregular.isEmpty()) {
            for (int i = 0; i < verticesIrregular.size(); i++) {
                Point p = verticesIrregular.get(i);
                g2.fillOval(p.x - 4, p.y - 4, 8, 8);

                if (i > 0) {
                    Point ant = verticesIrregular.get(i - 1);
                    g2.drawLine(ant.x, ant.y, p.x, p.y);
                }
            }

            if (puntoActual != null) {
                Point ultimo = verticesIrregular.get(verticesIrregular.size() - 1);
                g2.drawLine(ultimo.x, ultimo.y, puntoActual.x, puntoActual.y);
            }
        }

        g2.setStroke(originalStroke);
        g2.setColor(originalColor);
    }

    /**
     * Borra todo el contenido del lienzo.
     */
    public void limpiar() {
        figuras.clear();
        cancelarTrazadoActual();
        orden = 1;
        repaint();
    }

    /**
     * Cancela la figura que se estaba dibujando, pero no borra las ya terminadas.
     */
    public void cancelarTrazadoActual() {
        verticesIrregular.clear();
        primerClick = null;
        repaint();
    }

    /**
     * Carga una lista nueva de figuras en el lienzo.
     */
    public void setFiguras(List<Figura> nuevas) {
        limpiar();
        figuras.addAll(nuevas);
        orden = figuras.stream().mapToInt(Figura::getOrden).max().orElse(0) + 1;
        repaint();
    }

    // Métodos públicos usados por la vista/controlador.

    public List<Figura> getFiguras() {
        return new ArrayList<>(figuras);
    }

    public int getNumeroFiguras() {
        return figuras.size();
    }

    public boolean tieneFiguras() {
        return !figuras.isEmpty();
    }

    public void setHerramienta(TipoFigura herramienta) {
        this.herramienta = herramienta;
        primerClick = null;
        verticesIrregular.clear();
        repaint();
    }

    public void setColorTrazo(Color colorTrazo) {
        this.colorTrazo = colorTrazo;
    }

    public void setColorRelleno(Color colorRelleno) {
        this.colorRelleno = colorRelleno;
    }

    public void setRellena(boolean rellena) {
        this.rellena = rellena;
    }

    public void setLadosRegular(int ladosRegular) {
        this.ladosRegular = ladosRegular;
    }
}