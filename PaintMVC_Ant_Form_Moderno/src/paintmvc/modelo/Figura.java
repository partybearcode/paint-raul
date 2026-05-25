package paintmvc.modelo;

import java.awt.*;

/**
 * Clase base para todas las figuras del programa.
 *
 * Define los datos comunes que comparten puntos, rectas, circunferencias y
 * polígonos.
 *
 * Es abstracta porque no se dibuja una "Figura" genérica, sino figuras
 * concretas.
 */
public abstract class Figura {

    private int id;
    private int dibujoId;
    private int orden;
    private Color colorTrazo;
    private Color colorRelleno;
    private boolean rellena;
    private final TipoFigura tipo;

    protected Figura(TipoFigura tipo, Color colorTrazo, Color colorRelleno, boolean rellena) {
        this.tipo = tipo;
        this.colorTrazo = colorTrazo;
        this.colorRelleno = colorRelleno;
        this.rellena = rellena;
    }

    /**
     * Cada figura concreta debe saber cómo dibujarse en Swing.
     */
    public abstract void dibujar(Graphics2D g);

    /**
     * Cada figura concreta debe saber cómo convertirse a SVG.
     */
    public abstract String toSvg();

    /**
     * Genera los atributos comunes de estilo para SVG.
     *
     * Se usa en figuras cerradas como circunferencias y polígonos.
     */
    protected String svgStyle() {
        String fill = rellena ? toHex(colorRelleno) : "none";
        return "stroke=\"" + toHex(colorTrazo) + "\" stroke-width=\"2\" fill=\"" + fill + "\"";
    }

    /**
     * Convierte un color de Java a formato hexadecimal.
     *
     * Ejemplo: Color.BLACK -> #000000
     */
    public static String toHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    /**
     * Convierte un color hexadecimal guardado en BD de nuevo a un objeto Color.
     */
    public static Color fromHex(String s) {
        return Color.decode(s);
    }

    // Getters y setters usados por el modelo, el lienzo y la base de datos.
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDibujoId() {
        return dibujoId;
    }

    public void setDibujoId(int dibujoId) {
        this.dibujoId = dibujoId;
    }

    public int getOrden() {
        return orden;
    }

    public void setOrden(int orden) {
        this.orden = orden;
    }

    public Color getColorTrazo() {
        return colorTrazo;
    }

    public void setColorTrazo(Color colorTrazo) {
        this.colorTrazo = colorTrazo;
    }

    public Color getColorRelleno() {
        return colorRelleno;
    }

    public void setColorRelleno(Color colorRelleno) {
        this.colorRelleno = colorRelleno;
    }

    public boolean isRellena() {
        return rellena;
    }

    public void setRellena(boolean rellena) {
        this.rellena = rellena;
    }

    public TipoFigura getTipo() {
        return tipo;
    }
}
