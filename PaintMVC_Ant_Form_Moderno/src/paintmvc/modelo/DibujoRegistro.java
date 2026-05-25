package paintmvc.modelo;

/**
 * Representa un dibujo guardado en la base de datos.
 *
 * Se usa para mostrar los dibujos disponibles en listas o combos.
 */
public class DibujoRegistro {

    // Identificador del dibujo en la base de datos.
    private final int id;

    // Nombre visible del dibujo.
    private final String nombre;

    public DibujoRegistro(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    /**
     * Texto que se mostrará en componentes como JList o JComboBox.
     */
    @Override
    public String toString() {
        return id + " - " + nombre;
    }
}