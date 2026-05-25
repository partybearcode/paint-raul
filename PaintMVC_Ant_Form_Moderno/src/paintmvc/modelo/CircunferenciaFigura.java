package paintmvc.modelo;

import java.awt.*;

/**
 * Representa una circunferencia.
 *
 * Se define usando: - centro X - centro Y - radio
 */
public class CircunferenciaFigura extends Figura {

    private final int cx, cy, radio;

    public CircunferenciaFigura(int cx, int cy, int radio, Color trazo, Color relleno, boolean rellena) {
        super(TipoFigura.CIRCUNFERENCIA, trazo, relleno, rellena);
        this.cx = cx;
        this.cy = cy;
        this.radio = radio;
    }

    /**
     * Dibuja la circunferencia.
     *
     * Si está marcada como rellena, primero se pinta el interior y luego el
     * borde.
     */
    @Override
    public void dibujar(Graphics2D g) {
        if (isRellena()) {
            g.setColor(getColorRelleno());
            g.fillOval(cx - radio, cy - radio, radio * 2, radio * 2);
        }
        g.setColor(getColorTrazo());
        g.drawOval(cx - radio, cy - radio, radio * 2, radio * 2);
    }

    /**
     * Convierte la circunferencia a SVG.
     */
    @Override
    public String toSvg() {
        return String.format("<circle cx=\"%d\" cy=\"%d\" r=\"%d\" %s />", cx, cy, radio, svgStyle());
    }

    public int getCx() {
        return cx;
    }

    public int getCy() {
        return cy;
    }

    public int getRadio() {
        return radio;
    }
}
