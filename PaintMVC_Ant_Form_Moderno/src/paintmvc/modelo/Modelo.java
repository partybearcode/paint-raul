package paintmvc.modelo;

import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Modelo principal de la aplicación.
 *
 * Esta clase se encarga de la base de datos:
 * crear tablas, guardar dibujos, cargarlos, actualizarlos y borrarlos.
 */
public class Modelo {

    private final String servidorUrl;
    private final String usuario;
    private final String clave;

    // Nombre de la base de datos pedido en la tarea.
    private final String bd = "Paint";

    public Modelo(String servidorUrl, String usuario, String clave) {
        this.servidorUrl = servidorUrl;
        this.usuario = usuario;
        this.clave = clave;
    }

    /**
     * Conecta al servidor MySQL/MariaDB sin seleccionar una BD concreta.
     * Se usa para poder crear la base de datos Paint.
     */
    private Connection conectarServidor() throws SQLException {
        return DriverManager.getConnection(servidorUrl, usuario, clave);
    }

    /**
     * Conecta directamente a la base de datos Paint.
     */
    private Connection conectarBD() throws SQLException {
        return DriverManager.getConnection(servidorUrl + bd + "?serverTimezone=UTC", usuario, clave);
    }

    /**
     * Crea la base de datos y las tablas si no existen.
     */
    public void crearBDyTablas() throws SQLException {
        try (Connection c = conectarServidor(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS Paint CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci");
        }

        try (Connection c = conectarBD(); Statement st = c.createStatement()) {

            // Tabla principal de dibujos.
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS dibujos (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nombre VARCHAR(120) NOT NULL,
                    creado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    actualizado TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
                ) ENGINE=InnoDB
                """);

            /*
             * Tabla común para todas las figuras.
             * Guarda el tipo, colores, relleno y orden de pintado.
             */
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS figuras (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    dibujo_id INT NOT NULL,
                    tipo VARCHAR(30) NOT NULL,
                    orden_pintado INT NOT NULL,
                    color_trazo CHAR(7) NOT NULL,
                    color_relleno CHAR(7) NOT NULL,
                    rellena BOOLEAN NOT NULL,
                    CONSTRAINT fk_figura_dibujo FOREIGN KEY (dibujo_id) REFERENCES dibujos(id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """);

            // Datos específicos de los puntos.
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS puntos (
                    figura_id INT PRIMARY KEY,
                    x INT NOT NULL,
                    y INT NOT NULL,
                    CONSTRAINT fk_punto_figura FOREIGN KEY (figura_id) REFERENCES figuras(id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """);

            // Datos específicos de las rectas.
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS rectas (
                    figura_id INT PRIMARY KEY,
                    x1 INT NOT NULL, y1 INT NOT NULL,
                    x2 INT NOT NULL, y2 INT NOT NULL,
                    CONSTRAINT fk_recta_figura FOREIGN KEY (figura_id) REFERENCES figuras(id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """);

            // Datos específicos de las circunferencias.
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS circunferencias (
                    figura_id INT PRIMARY KEY,
                    cx INT NOT NULL,
                    cy INT NOT NULL,
                    radio INT NOT NULL,
                    CONSTRAINT fk_circ_figura FOREIGN KEY (figura_id) REFERENCES figuras(id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """);

            // Información general de los polígonos.
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS poligonos (
                    figura_id INT PRIMARY KEY,
                    regular BOOLEAN NOT NULL,
                    n_lados INT NOT NULL,
                    CONSTRAINT fk_pol_figura FOREIGN KEY (figura_id) REFERENCES figuras(id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """);

            /*
             * Vértices de cada polígono.
             * El campo indice conserva el orden de los puntos.
             */
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS vertices_poligono (
                    figura_id INT NOT NULL,
                    indice INT NOT NULL,
                    x INT NOT NULL,
                    y INT NOT NULL,
                    PRIMARY KEY (figura_id, indice),
                    CONSTRAINT fk_vertice_poligono FOREIGN KEY (figura_id) REFERENCES poligonos(figura_id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """);
        }
    }

    /**
     * Guarda un dibujo nuevo junto con todas sus figuras.
     */
    public int guardarDibujo(String nombre, List<Figura> figuras) throws SQLException {
        try (Connection c = conectarBD()) {
            c.setAutoCommit(false);

            try {
                int dibujoId;

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO dibujos(nombre) VALUES (?)",
                        Statement.RETURN_GENERATED_KEYS
                )) {
                    ps.setString(1, nombre);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        dibujoId = rs.getInt(1);
                    }
                }

                insertarFiguras(c, dibujoId, figuras);
                c.commit();
                return dibujoId;

            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    /**
     * Actualiza un dibujo existente.
     *
     * Primero cambia su nombre, luego borra sus figuras antiguas
     * y finalmente inserta las nuevas.
     */
    public void actualizarDibujo(int dibujoId, String nombre, List<Figura> figuras) throws SQLException {
        try (Connection c = conectarBD()) {
            c.setAutoCommit(false);

            try {
                try (PreparedStatement ps = c.prepareStatement("UPDATE dibujos SET nombre=? WHERE id=?")) {
                    ps.setString(1, nombre);
                    ps.setInt(2, dibujoId);
                    ps.executeUpdate();
                }

                /*
                 * Al borrar de figuras, las tablas hijas se limpian solas
                 * gracias a ON DELETE CASCADE.
                 */
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM figuras WHERE dibujo_id=?")) {
                    ps.setInt(1, dibujoId);
                    ps.executeUpdate();
                }

                insertarFiguras(c, dibujoId, figuras);
                c.commit();

            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    /**
     * Inserta todas las figuras de un dibujo.
     */
    private void insertarFiguras(Connection c, int dibujoId, List<Figura> figuras) throws SQLException {
        figuras.sort(Comparator.comparingInt(Figura::getOrden));

        int orden = 1;

        for (Figura f : figuras) {
            f.setOrden(orden++);

            int figuraId = insertarFiguraBase(c, dibujoId, f);

            if (f instanceof PuntoFigura p) insertarPunto(c, figuraId, p);
            else if (f instanceof RectaFigura r) insertarRecta(c, figuraId, r);
            else if (f instanceof CircunferenciaFigura circ) insertarCircunferencia(c, figuraId, circ);
            else if (f instanceof PoligonoFigura pol) insertarPoligono(c, figuraId, pol);
        }
    }

    /**
     * Inserta la información común de cualquier figura.
     */
    private int insertarFiguraBase(Connection c, int dibujoId, Figura f) throws SQLException {
        String sql = "INSERT INTO figuras(dibujo_id,tipo,orden_pintado,color_trazo,color_relleno,rellena) VALUES (?,?,?,?,?,?)";

        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, dibujoId);
            ps.setString(2, f.getTipo().name());
            ps.setInt(3, f.getOrden());
            ps.setString(4, Figura.toHex(f.getColorTrazo()));
            ps.setString(5, Figura.toHex(f.getColorRelleno()));
            ps.setBoolean(6, f.isRellena());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void insertarPunto(Connection c, int id, PuntoFigura p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO puntos(figura_id,x,y) VALUES (?,?,?)")) {
            ps.setInt(1, id);
            ps.setInt(2, p.getX());
            ps.setInt(3, p.getY());
            ps.executeUpdate();
        }
    }

    private void insertarRecta(Connection c, int id, RectaFigura r) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO rectas(figura_id,x1,y1,x2,y2) VALUES (?,?,?,?,?)")) {
            ps.setInt(1, id);
            ps.setInt(2, r.getX1());
            ps.setInt(3, r.getY1());
            ps.setInt(4, r.getX2());
            ps.setInt(5, r.getY2());
            ps.executeUpdate();
        }
    }

    private void insertarCircunferencia(Connection c, int id, CircunferenciaFigura circ) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO circunferencias(figura_id,cx,cy,radio) VALUES (?,?,?,?)")) {
            ps.setInt(1, id);
            ps.setInt(2, circ.getCx());
            ps.setInt(3, circ.getCy());
            ps.setInt(4, circ.getRadio());
            ps.executeUpdate();
        }
    }

    /**
     * Inserta un polígono y sus vértices.
     */
    private void insertarPoligono(Connection c, int id, PoligonoFigura pol) throws SQLException {
        List<Point> vs = pol.getVertices();

        try (PreparedStatement ps = c.prepareStatement("INSERT INTO poligonos(figura_id,regular,n_lados) VALUES (?,?,?)")) {
            ps.setInt(1, id);
            ps.setBoolean(2, pol.isRegular());
            ps.setInt(3, vs.size());
            ps.executeUpdate();
        }

        try (PreparedStatement ps = c.prepareStatement("INSERT INTO vertices_poligono(figura_id,indice,x,y) VALUES (?,?,?,?)")) {
            for (int i = 0; i < vs.size(); i++) {
                ps.setInt(1, id);
                ps.setInt(2, i);
                ps.setInt(3, vs.get(i).x);
                ps.setInt(4, vs.get(i).y);
                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    /**
     * Devuelve los dibujos guardados, ordenados por última actualización.
     */
    public List<DibujoRegistro> listarDibujos() throws SQLException {
        List<DibujoRegistro> lista = new ArrayList<>();

        try (Connection c = conectarBD();
             PreparedStatement ps = c.prepareStatement("SELECT id,nombre FROM dibujos ORDER BY actualizado DESC")) {

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new DibujoRegistro(rs.getInt("id"), rs.getString("nombre")));
                }
            }
        }

        return lista;
    }

    /**
     * Carga todas las figuras de un dibujo desde la base de datos.
     */
    public List<Figura> cargarDibujo(int dibujoId) throws SQLException {
        List<Figura> figuras = new ArrayList<>();

        String sql = "SELECT * FROM figuras WHERE dibujo_id=? ORDER BY orden_pintado";

        try (Connection c = conectarBD(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, dibujoId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int figuraId = rs.getInt("id");
                    TipoFigura tipo = TipoFigura.valueOf(rs.getString("tipo"));
                    int orden = rs.getInt("orden_pintado");

                    Color trazo = Figura.fromHex(rs.getString("color_trazo"));
                    Color relleno = Figura.fromHex(rs.getString("color_relleno"));
                    boolean rellena = rs.getBoolean("rellena");

                    Figura f = switch (tipo) {
                        case PUNTO -> leerPunto(c, figuraId, trazo);
                        case RECTA -> leerRecta(c, figuraId, trazo);
                        case CIRCUNFERENCIA -> leerCircunferencia(c, figuraId, trazo, relleno, rellena);
                        case POLIGONO_REGULAR, POLIGONO_IRREGULAR ->
                                leerPoligono(c, figuraId, tipo == TipoFigura.POLIGONO_REGULAR, trazo, relleno, rellena);
                    };

                    f.setId(figuraId);
                    f.setDibujoId(dibujoId);
                    f.setOrden(orden);

                    figuras.add(f);
                }
            }
        }

        return figuras;
    }

    private PuntoFigura leerPunto(Connection c, int id, Color trazo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT x,y FROM puntos WHERE figura_id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            rs.next();

            return new PuntoFigura(rs.getInt("x"), rs.getInt("y"), trazo);
        }
    }

    private RectaFigura leerRecta(Connection c, int id, Color trazo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT x1,y1,x2,y2 FROM rectas WHERE figura_id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            rs.next();

            return new RectaFigura(
                    rs.getInt("x1"),
                    rs.getInt("y1"),
                    rs.getInt("x2"),
                    rs.getInt("y2"),
                    trazo
            );
        }
    }

    private CircunferenciaFigura leerCircunferencia(
            Connection c,
            int id,
            Color trazo,
            Color relleno,
            boolean rellena
    ) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT cx,cy,radio FROM circunferencias WHERE figura_id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            rs.next();

            return new CircunferenciaFigura(
                    rs.getInt("cx"),
                    rs.getInt("cy"),
                    rs.getInt("radio"),
                    trazo,
                    relleno,
                    rellena
            );
        }
    }

    private PoligonoFigura leerPoligono(
            Connection c,
            int id,
            boolean regular,
            Color trazo,
            Color relleno,
            boolean rellena
    ) throws SQLException {
        List<Point> vs = new ArrayList<>();

        try (PreparedStatement ps = c.prepareStatement("SELECT x,y FROM vertices_poligono WHERE figura_id=? ORDER BY indice")) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vs.add(new Point(rs.getInt("x"), rs.getInt("y")));
                }
            }
        }

        return new PoligonoFigura(vs, regular, trazo, relleno, rellena);
    }

    /**
     * Borra un dibujo.
     *
     * Las figuras se borran automáticamente por las claves foráneas
     * con ON DELETE CASCADE.
     */
    public void borrarDibujo(int dibujoId) throws SQLException {
        try (Connection c = conectarBD();
             PreparedStatement ps = c.prepareStatement("DELETE FROM dibujos WHERE id=?")) {

            ps.setInt(1, dibujoId);
            ps.executeUpdate();
        }
    }
}