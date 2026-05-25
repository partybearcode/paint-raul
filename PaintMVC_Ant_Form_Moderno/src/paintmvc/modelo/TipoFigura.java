package paintmvc.modelo;

/**
 * Enum que representa las herramientas o tipos de figura que puede dibujar el
 * programa.
 *
 * Usar un enum evita trabajar con textos sueltos como "recta" o "punto", que
 * podrían escribirse mal fácilmente.
 */
public enum TipoFigura {
    PUNTO("Punto"),
    RECTA("Recta"),
    CIRCUNFERENCIA("Circunferencia"),
    POLIGONO_REGULAR("Polígono regular"),
    POLIGONO_IRREGULAR("Polígono irregular");

    private final String texto;

    TipoFigura(String texto) {
        this.texto = texto;
    }

    /**
     * Devuelve el texto visible del tipo de figura.
     *
     * Esto permite que el JComboBox muestre nombres bonitos en lugar de PUNTO,
     * RECTA, etc.
     */
    @Override
    public String toString() {
        return texto;
    }
}
