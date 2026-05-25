package paintmvc.modelo;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa un polígono.
 *
 * Puede ser regular o irregular, pero en ambos casos se guarda como una lista
 * de vértices.
 */
public class PoligonoFigura extends Figura {

    private final List<Point> vertices;
    private final boolean regular;

    public PoligonoFigura(List<Point> vertices, boolean regular, Color trazo, Color relleno, boolean rellena) {
        super(regular ? TipoFigura.POLIGONO_REGULAR : TipoFigura.POLIGONO_IRREGULAR, trazo, relleno, rellena);

        // Se copia la lista para proteger los datos internos del objeto.
        this.vertices = new ArrayList<>(vertices);
        this.regular = regular;
    }

    /**
     * Dibuja el polígono en el lienzo.
     */
    @Override
    public void dibujar(Graphics2D g) {
        int n = vertices.size();
        int[] xs = new int[n];
        int[] ys = new int[n];
        /*
         * Graphics2D necesita los puntos separados en dos arrays:
         * uno para coordenadas X y otro para coordenadas Y.
         */
        for (int i = 0; i < n; i++) {
            xs[i] = vertices.get(i).x;
            ys[i] = vertices.get(i).y;
        }
        if (isRellena()) {
            g.setColor(getColorRelleno());
            g.fillPolygon(xs, ys, n);
        }
        g.setColor(getColorTrazo());
        g.drawPolygon(xs, ys, n);
    }
    
    /**
     * Convierte el polígono a SVG.
     */

    @Override
    public String toSvg() {
        StringBuilder pts = new StringBuilder();
        for (Point p : vertices) {
            pts.append(p.x).append(',').append(p.y).append(' ');
        }
        return String.format("<polygon points=\"%s\" %s />", pts.toString().trim(), svgStyle());
    }
    
    /**
     * Devuelve una copia de los vértices.
     */

    public List<Point> getVertices() {
        return new ArrayList<>(vertices);
    }

    public boolean isRegular() {
        return regular;
    }
}
