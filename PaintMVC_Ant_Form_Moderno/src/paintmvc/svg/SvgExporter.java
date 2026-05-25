package paintmvc.svg;

import paintmvc.modelo.Figura;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/**
 * Clase encargada de exportar las figuras del lienzo a un archivo SVG.
 */
public class SvgExporter {

    /**
     * Genera un archivo SVG con todas las figuras del dibujo.
     *
     * @param archivo ruta donde se guardará el SVG.
     * @param figuras lista de figuras a exportar.
     * @param ancho ancho del lienzo.
     * @param alto alto del lienzo.
     */
    public void exportar(Path archivo, List<Figura> figuras, int ancho, int alto) throws IOException {

        /*
         * SVG pinta los elementos en el orden en el que aparecen.
         * Por eso ordenamos las figuras antes de exportarlas.
         */
        figuras.sort(Comparator.comparingInt(Figura::getOrden));

        StringBuilder sb = new StringBuilder();

        // Cabecera del archivo SVG.
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");

        // Etiqueta principal del SVG con tamaño y sistema de coordenadas.
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(ancho)
          .append("\" height=\"").append(alto).append("\" viewBox=\"0 0 ")
          .append(ancho).append(' ').append(alto).append("\">\n");

        // Fondo blanco, igual que el lienzo de la aplicación.
        sb.append("  <rect width=\"100%\" height=\"100%\" fill=\"white\"/>\n");

        // Cada figura genera su propia etiqueta SVG.
        for (Figura f : figuras) {
            sb.append("  ").append(f.toSvg()).append("\n");
        }

        sb.append("</svg>\n");

        // Guardamos el contenido en disco usando UTF-8.
        Files.writeString(archivo, sb.toString(), StandardCharsets.UTF_8);
    }
}