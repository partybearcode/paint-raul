package paintmvc.svg;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import paintmvc.modelo.CircunferenciaFigura;
import paintmvc.modelo.Figura;
import paintmvc.modelo.PoligonoFigura;
import paintmvc.modelo.PuntoFigura;
import paintmvc.modelo.RectaFigura;

import javax.xml.parsers.DocumentBuilderFactory;
import java.awt.Color;
import java.awt.Point;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Clase encargada de importar SVG sencillos.
 *
 * Está pensada sobre todo para abrir SVG generados por este mismo programa.
 *
 * Figuras compatibles:
 * - line
 * - circle
 * - polygon
 * - polyline
 */
public class SvgImporter {

    /**
     * Lee un archivo SVG y lo convierte en una lista de figuras del programa.
     */
    public List<Figura> importar(Path archivo) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        
        /*
         * Desactivamos DOCTYPE por seguridad.
         * Así evitamos ciertos problemas al leer XML externo.
         */

        factory.setNamespaceAware(false);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Document doc = factory.newDocumentBuilder().parse(archivo.toFile());
        doc.getDocumentElement().normalize();

        List<Figura> figuras = new ArrayList<>();
        recorrer(doc.getDocumentElement(), figuras);

        // Reasignamos el orden de pintado según aparecen en el SVG.
        int orden = 1;
        for (Figura f : figuras) f.setOrden(orden++);
        return figuras;
    }

    /**
     * Recorre el XML buscando etiquetas que sean figuras compatibles.
     */
    private void recorrer(Element elemento, List<Figura> figuras) {
        agregarSiEsFigura(elemento, figuras);
        NodeList hijos = elemento.getChildNodes();
        for (int i = 0; i < hijos.getLength(); i++) {
            Node n = hijos.item(i);
            if (n instanceof Element e) recorrer(e, figuras);
        }
    }
    
    /**
     * Detecta el tipo de etiqueta SVG y crea la figura correspondiente.
     */

    private void agregarSiEsFigura(Element e, List<Figura> figuras) {
        String tag = nombreTag(e);
        try {
            switch (tag) {
                case "line" -> figuras.add(leerLinea(e));
                case "circle" -> figuras.add(leerCirculoOPunto(e));
                case "polygon" -> {
                    PoligonoFigura p = leerPoligono(e, true);
                    if (p != null) figuras.add(p);
                }
                case "polyline" -> agregarPolylineComoRectas(e, figuras);
                default -> { 
                    // Si no es una figura compatible, se ignora.
                }
            }
        } catch (RuntimeException ex) {
            // Si una figura concreta viene incompleta, se ignora para poder abrir el resto del SVG.
        }
    }
    
    /**
     * Obtiene el nombre de la etiqueta sin importar si tiene namespace.
     */

    private String nombreTag(Element e) {
        String n = e.getLocalName();
        if (n == null || n.isBlank()) n = e.getTagName();
        int dosPuntos = n.indexOf(':');
        if (dosPuntos >= 0) n = n.substring(dosPuntos + 1);
        return n.toLowerCase(Locale.ROOT);
    }

    private RectaFigura leerLinea(Element e) {
        Color trazo = colorDe(e, "stroke", Color.BLACK);
        return new RectaFigura(entero(e, "x1"), entero(e, "y1"), entero(e, "x2"), entero(e, "y2"), trazo);
    }

    /**
     * Lee un circle.
     *
     * Si el radio es muy pequeño, se interpreta como punto.
     */
    private Figura leerCirculoOPunto(Element e) {
        int cx = entero(e, "cx");
        int cy = entero(e, "cy");
        int r = entero(e, "r");
        Color trazo = colorDe(e, "stroke", Color.BLACK);
        Color relleno = colorDe(e, "fill", trazo);
        boolean rellena = tieneRelleno(e);

        if (r <= 4 && rellena && coloresIguales(trazo, relleno)) {
            return new PuntoFigura(cx, cy, trazo);
        }
        return new CircunferenciaFigura(cx, cy, r, trazo, relleno, rellena);
    }

    private PoligonoFigura leerPoligono(Element e, boolean cerrado) {
        List<Point> puntos = leerPuntos(e.getAttribute("points"));
        if (puntos.size() < 3 || !cerrado) return null;
        Color trazo = colorDe(e, "stroke", Color.BLACK);
        Color relleno = colorDe(e, "fill", new Color(255, 200, 80));
        boolean rellena = tieneRelleno(e);
        return new PoligonoFigura(puntos, false, trazo, relleno, rellena);
    }
    
    /**
     * SVG polyline es una línea quebrada abierta.
     * Como el programa no tiene figura polyline, se convierte en varias rectas.
     */

    private void agregarPolylineComoRectas(Element e, List<Figura> figuras) {
        List<Point> puntos = leerPuntos(e.getAttribute("points"));
        if (puntos.size() < 2) return;
        Color trazo = colorDe(e, "stroke", Color.BLACK);
        for (int i = 0; i < puntos.size() - 1; i++) {
            Point a = puntos.get(i);
            Point b = puntos.get(i + 1);
            figuras.add(new RectaFigura(a.x, a.y, b.x, b.y, trazo));
        }
    }

    /**
     * Convierte el atributo points de SVG en una lista de puntos.
     */
    private List<Point> leerPuntos(String points) {
        List<Point> lista = new ArrayList<>();
        if (points == null || points.isBlank()) return lista;
        String normalizado = points.trim().replace(',', ' ');
        String[] partes = normalizado.split("\\s+");
        for (int i = 0; i + 1 < partes.length; i += 2) {
            int x = parseNumero(partes[i]);
            int y = parseNumero(partes[i + 1]);
            lista.add(new Point(x, y));
        }
        return lista;
    }

    private int entero(Element e, String attr) {
        return parseNumero(e.getAttribute(attr));
    }

    private int parseNumero(String valor) {
        if (valor == null || valor.isBlank()) return 0;
        String limpio = valor.trim().replace("px", "");
        return (int) Math.round(Double.parseDouble(limpio));
    }

    /**
     * Comprueba si una figura SVG tiene relleno real.
     */
    private boolean tieneRelleno(Element e) {
        String fill = atributoOEstilo(e, "fill");
        return fill != null && !fill.isBlank()
                && !fill.equalsIgnoreCase("none")
                && !fill.equalsIgnoreCase("transparent");
    }
    /**
     * Obtiene un color desde atributo SVG o desde style.
     */

    private Color colorDe(Element e, String attr, Color porDefecto) {
        String valor = atributoOEstilo(e, attr);
        if (valor == null || valor.isBlank() || valor.equalsIgnoreCase("none") || valor.equalsIgnoreCase("transparent")) {
            return porDefecto;
        }
        valor = valor.trim().toLowerCase(Locale.ROOT);
        try {
            if (valor.startsWith("#")) return Color.decode(normalizarHex(valor));
            if (valor.startsWith("rgb")) return parseRgb(valor);
            return colorNombrado(valor, porDefecto);
        } catch (Exception ex) {
            return porDefecto;
        }
    }

    private String atributoOEstilo(Element e, String attr) {
        if (e.hasAttribute(attr)) return e.getAttribute(attr);
        Map<String, String> estilos = estilos(e.getAttribute("style"));
        return estilos.get(attr);
    }
    
    /**
     * Convierte el atributo style de SVG en pares clave-valor.
     */

    private Map<String, String> estilos(String style) {
        Map<String, String> m = new HashMap<>();
        if (style == null) return m;
        for (String parte : style.split(";")) {
            String[] kv = parte.split(":", 2);
            if (kv.length == 2) m.put(kv[0].trim().toLowerCase(Locale.ROOT), kv[1].trim());
        }
        return m;
    }
    
    /**
     * Permite leer colores abreviados como #fff.
     */

    private String normalizarHex(String hex) {
        if (hex.length() == 4) {
            char r = hex.charAt(1), g = hex.charAt(2), b = hex.charAt(3);
            return "#" + r + r + g + g + b + b;
        }
        return hex;
    }

    private Color parseRgb(String valor) {
        int ini = valor.indexOf('(');
        int fin = valor.indexOf(')');
        String[] partes = valor.substring(ini + 1, fin).split(",");
        int r = Integer.parseInt(partes[0].trim());
        int g = Integer.parseInt(partes[1].trim());
        int b = Integer.parseInt(partes[2].trim());
        return new Color(r, g, b);
    }
    
    /**
     * Soporte básico para colores escritos por nombre.
     */

    private Color colorNombrado(String nombre, Color porDefecto) {
        return switch (nombre) {
            case "black" -> Color.BLACK;
            case "white" -> Color.WHITE;
            case "red" -> Color.RED;
            case "green" -> Color.GREEN;
            case "blue" -> Color.BLUE;
            case "yellow" -> Color.YELLOW;
            case "orange" -> Color.ORANGE;
            case "gray", "grey" -> Color.GRAY;
            case "cyan" -> Color.CYAN;
            case "magenta" -> Color.MAGENTA;
            default -> porDefecto;
        };
    }

    private boolean coloresIguales(Color a, Color b) {
        return a.getRed() == b.getRed() && a.getGreen() == b.getGreen() && a.getBlue() == b.getBlue();
    }
}
