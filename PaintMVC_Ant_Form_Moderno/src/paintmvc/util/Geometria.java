package paintmvc.util;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase auxiliar con operaciones geométricas.
 *
 * Aquí no se dibuja nada. Solo se calculan distancias,
 * vértices y cruces entre segmentos.
 */
public final class Geometria {

    // Constructor privado porque esta clase solo tiene métodos static.
    private Geometria() {}

    /**
     * Calcula la distancia entre dos puntos.
     * Se usa, por ejemplo, para obtener el radio de una circunferencia.
     */
    public static int distancia(Point a, Point b) {
        return (int) Math.round(a.distance(b));
    }

    /**
     * Calcula los vértices de un polígono regular.
     *
     * El primer punto es el centro y el segundo indica un vértice.
     * Con eso se obtiene el radio y la orientación del polígono.
     */
    public static List<Point> poligonoRegular(Point centro, Point vertice, int lados) {
        List<Point> puntos = new ArrayList<>();

        double radio = centro.distance(vertice);
        double anguloInicial = Math.atan2(vertice.y - centro.y, vertice.x - centro.x);

        for (int i = 0; i < lados; i++) {
            double a = anguloInicial + i * (2 * Math.PI / lados);
            int x = (int) Math.round(centro.x + radio * Math.cos(a));
            int y = (int) Math.round(centro.y + radio * Math.sin(a));
            puntos.add(new Point(x, y));
        }

        return puntos;
    }

    /**
     * Comprueba si se puede añadir un vértice al polígono irregular
     * sin que el nuevo lado corte algún lado anterior.
     */
    public static boolean puedeAgregarVertice(List<Point> vertices, Point nuevo) {
        if (vertices.size() < 2) return true;

        Point ultimo = vertices.get(vertices.size() - 1);

        /*
         * Se compara el nuevo segmento con los lados anteriores.
         * No se compara con el lado inmediatamente anterior porque comparten punto.
         */
        for (int i = 0; i < vertices.size() - 2; i++) {
            if (segmentosSeCortan(vertices.get(i), vertices.get(i + 1), ultimo, nuevo)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Comprueba si el polígono irregular puede cerrarse sin cruces.
     */
    public static boolean puedeCerrarPoligono(List<Point> vertices) {
        if (vertices.size() < 3) return false;

        Point ultimo = vertices.get(vertices.size() - 1);
        Point primero = vertices.get(0);

        /*
         * Se comprueba el lado de cierre contra los lados no adyacentes.
         */
        for (int i = 1; i < vertices.size() - 2; i++) {
            if (segmentosSeCortan(vertices.get(i), vertices.get(i + 1), ultimo, primero)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Comprueba si dos segmentos se cortan.
     */
    private static boolean segmentosSeCortan(Point p1, Point q1, Point p2, Point q2) {
        int o1 = orientacion(p1, q1, p2);
        int o2 = orientacion(p1, q1, q2);
        int o3 = orientacion(p2, q2, p1);
        int o4 = orientacion(p2, q2, q1);

        // Caso general.
        if (o1 != o2 && o3 != o4) return true;

        // Casos especiales: puntos alineados.
        if (o1 == 0 && enSegmento(p1, p2, q1)) return true;
        if (o2 == 0 && enSegmento(p1, q2, q1)) return true;
        if (o3 == 0 && enSegmento(p2, p1, q2)) return true;

        return o4 == 0 && enSegmento(p2, q1, q2);
    }

    /**
     * Devuelve la orientación de tres puntos:
     * 0 = alineados, 1 = horario, 2 = antihorario.
     */
    private static int orientacion(Point p, Point q, Point r) {
        long val = (long) (q.y - p.y) * (r.x - q.x)
                - (long) (q.x - p.x) * (r.y - q.y);

        if (val == 0) return 0;
        return val > 0 ? 1 : 2;
    }

    /**
     * Comprueba si q está dentro del segmento formado por p y r.
     */
    private static boolean enSegmento(Point p, Point q, Point r) {
        return q.x <= Math.max(p.x, r.x) && q.x >= Math.min(p.x, r.x)
            && q.y <= Math.max(p.y, r.y) && q.y >= Math.min(p.y, r.y);
    }
}