package paintmvc.modelo;

import java.awt.*;

/**
 * Representa un punto dibujado en el lienzo.
 *
 * Aunque visualmente se pinta como un pequeño círculo, lógicamente es un punto
 * con coordenadas X e Y.
 */
public class PuntoFigura extends Figura {

    private final int x;
    private final int y;

    public PuntoFigura(int x, int y, Color trazo) {
        super(TipoFigura.PUNTO, trazo, trazo, true);
        this.x = x;
        this.y = y;
    }

    /**
     * Dibuja el punto en Swing.
     *
     * Se pinta como un círculo pequeño para que sea visible.
     */
    @Override
    public void dibujar(Graphics2D g) {
        g.setColor(getColorTrazo());
        g.fillOval(x - 3, y - 3, 6, 6);
    }

    /**
     * Convierte el punto a SVG.
     *
     * En SVG se representa como un circle pequeño.
     */
    @Override
    public String toSvg() {
        return String.format("<circle cx=\"%d\" cy=\"%d\" r=\"3\" stroke=\"%s\" fill=\"%s\" />",
                x, y, toHex(getColorTrazo()), toHex(getColorTrazo()));
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
