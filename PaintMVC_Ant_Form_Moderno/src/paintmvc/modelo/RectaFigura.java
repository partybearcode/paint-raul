package paintmvc.modelo;

import java.awt.*;

/**
 * Representa una recta dibujada entre dos puntos.
 *
 * Se guarda con cuatro coordenadas: punto inicial y punto final.
 */
public class RectaFigura extends Figura {

    private final int x1, y1, x2, y2;

    public RectaFigura(int x1, int y1, int x2, int y2, Color trazo) {
        super(TipoFigura.RECTA, trazo, trazo, false);
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    /**
     * Dibuja la recta en el lienzo usando Graphics2D.
     */
    @Override
    public void dibujar(Graphics2D g) {
        g.setColor(getColorTrazo());
        g.drawLine(x1, y1, x2, y2);
    }

    /**
     * Convierte la recta a una etiqueta SVG line.
     */
    @Override
    public String toSvg() {
        return String.format("<line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"%s\" stroke-width=\"2\" />",
                x1, y1, x2, y2, toHex(getColorTrazo()));
    }

    public int getX1() {
        return x1;
    }

    public int getY1() {
        return y1;
    }

    public int getX2() {
        return x2;
    }

    public int getY2() {
        return y2;
    }
}
