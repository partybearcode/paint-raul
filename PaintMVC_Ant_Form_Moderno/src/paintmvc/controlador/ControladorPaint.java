package paintmvc.controlador;

import paintmvc.modelo.DibujoRegistro;
import paintmvc.modelo.Figura;
import paintmvc.modelo.Modelo;
import paintmvc.svg.SvgExporter;
import paintmvc.svg.SvgImporter;
import paintmvc.vista.FrmPaint;

import java.awt.event.ActionEvent;
import java.io.File;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador principal del programa.
 *
 * Su función es conectar la vista con el modelo.
 *
 * La vista muestra botones, menús y el lienzo.
 * El modelo trabaja con la base de datos.
 * El controlador decide qué hacer cuando el usuario pulsa algo.
 */

public class ControladorPaint {
    private final Modelo modelo;
    private final FrmPaint vista;
    

    // Clases auxiliares para exportar e importar SVG.

    private final SvgExporter svgExporter = new SvgExporter();
    private final SvgImporter svgImporter = new SvgImporter();

    public ControladorPaint(Modelo modelo, FrmPaint vista) {
        this.modelo = modelo;
        this.vista = vista;
        // La vista recibe el controlador para asociar botones y menús.
        this.vista.setControlador(this);
    }
    
    /**
     * Arranca la aplicación.
     *
     * Crea la base de datos, carga la lista de dibujos
     * y muestra la ventana.
     */

    public void iniciar() {
        try {
            modelo.crearBDyTablas();
            refrescarLista();
            vista.actualizarEstado("Base de datos Paint lista. Empieza a dibujar o abre un SVG.");
        } catch (SQLException ex) {
            vista.error(ex);
            vista.actualizarEstado("No se pudo conectar con la base de datos. Revisa usuario, clave y conector JDBC.");
        }
        vista.setVisible(true);
    }
    
    /**
     * Limpia el lienzo para empezar un dibujo nuevo.
     */

    public void nuevo(ActionEvent e) {
        if (vista.getLienzo().tieneFiguras()
                && !vista.confirmar("¿Quieres borrar el lienzo actual e iniciar un dibujo desde cero?")) {
            return;
        }
        vista.getLienzo().limpiar();
        vista.setNombreDibujo("Mi dibujo");
        vista.actualizarEstado("Lienzo limpio. Dibujo iniciado desde cero.");
    }
    
    /**
     * Abre un archivo SVG compatible y lo carga en el lienzo.
     */

    public void abrirSvg(ActionEvent e) {
        try {
            File archivo = vista.elegirArchivoSvgAbrir();
            if (archivo == null) return;
            if (vista.getLienzo().tieneFiguras()
                    && !vista.confirmar("Se sustituirá el lienzo actual por el SVG. ¿Continuar?")) {
                return;
            }
            List<Figura> figuras = svgImporter.importar(archivo.toPath());
            vista.getLienzo().setFiguras(figuras);
            vista.setNombreDibujo(nombreSinExtension(archivo.getName()));
            vista.actualizarEstado("SVG abierto: " + archivo.getName() + " | Figuras importadas: " + figuras.size());
            if (figuras.isEmpty()) {
                vista.informar("El SVG se abrió, pero no se encontraron figuras compatibles.\nCompatibles: line, circle, polygon y polyline.");
            }
        } catch (Exception ex) {
            vista.error(ex);
        }
    }

    /**
     * Guarda el dibujo actual como un dibujo nuevo en la base de datos.
     */
    public void guardar(ActionEvent e) {
        try {
            String nombre = validarNombre();
            int id = modelo.guardarDibujo(nombre, vista.getLienzo().getFiguras());
            refrescarLista();
            vista.actualizarEstado("Dibujo guardado en BD con id " + id + ".");
            vista.informar("Dibujo guardado con id " + id);
        } catch (Exception ex) {
            vista.error(ex);
        }
    }
    
    /**
     * Actualiza el dibujo seleccionado en la base de datos.
     */

    public void actualizar(ActionEvent e) {
        DibujoRegistro seleccionado = vista.getDibujoSeleccionado();
        if (seleccionado == null) { vista.informar("Selecciona un dibujo de la lista."); return; }
        try {
            modelo.actualizarDibujo(seleccionado.getId(), validarNombre(), vista.getLienzo().getFiguras());
            refrescarLista();
            vista.actualizarEstado("Dibujo actualizado: " + seleccionado.getNombre());
            vista.informar("Dibujo actualizado.");
        } catch (Exception ex) {
            vista.error(ex);
        }
    }
    
    /**
     * Carga en el lienzo el dibujo seleccionado de la base de datos.
     */

    public void cargar(ActionEvent e) {
        DibujoRegistro seleccionado = vista.getDibujoSeleccionado();
        if (seleccionado == null) { vista.informar("Selecciona un dibujo de la lista."); return; }
        try {
            if (vista.getLienzo().tieneFiguras()
                    && !vista.confirmar("Se sustituirá el lienzo actual por el dibujo guardado. ¿Continuar?")) {
                return;
            }
            vista.getLienzo().setFiguras(modelo.cargarDibujo(seleccionado.getId()));
            vista.setNombreDibujo(seleccionado.getNombre());
            vista.actualizarEstado("Dibujo cargado desde BD: " + seleccionado.getNombre());
        } catch (Exception ex) {
            vista.error(ex);
        }
    }
    
    /**
     * Borra de la base de datos el dibujo seleccionado.
     */

    public void borrar(ActionEvent e) {
        DibujoRegistro seleccionado = vista.getDibujoSeleccionado();
        if (seleccionado == null) { vista.informar("Selecciona un dibujo de la lista."); return; }
        if (!vista.confirmar("¿Seguro que quieres borrar de la base de datos el dibujo seleccionado?")) return;
        try {
            modelo.borrarDibujo(seleccionado.getId());
            vista.getLienzo().limpiar();
            refrescarLista();
            vista.actualizarEstado("Dibujo borrado de la BD. Lienzo limpio.");
            vista.informar("Dibujo borrado.");
        } catch (Exception ex) {
            vista.error(ex);
        }
    }
    /**
     * Exporta el dibujo actual a un archivo SVG.
     */

    public void exportarSvg(ActionEvent e) {
        try {
            File archivo = vista.elegirArchivoSvgGuardar();
            if (archivo == null) return;
            if (!archivo.getName().toLowerCase().endsWith(".svg")) {
                archivo = new File(archivo.getParentFile(), archivo.getName() + ".svg");
            }
            svgExporter.exportar(archivo.toPath(), vista.getLienzo().getFiguras(),
                    vista.getLienzo().getWidth(), vista.getLienzo().getHeight());
            vista.actualizarEstado("SVG exportado: " + archivo.getName());
            vista.informar("SVG exportado en:\n" + archivo.getAbsolutePath());
        } catch (Exception ex) {
            vista.error(ex);
        }
    }
    
    /**
     * Cierra la aplicación, preguntando antes si hay figuras en el lienzo.
     */

    public void salir(ActionEvent e) {
        if (!vista.getLienzo().tieneFiguras() || vista.confirmar("¿Seguro que quieres salir?")) {
            vista.dispose();
            System.exit(0);
        }
    }
    
    /**
     * Comprueba que el nombre del dibujo no esté vacío.
     */

    private String validarNombre() {
        String nombre = vista.getNombreDibujo();
        if (nombre.isBlank()) throw new IllegalArgumentException("El nombre no puede estar vacío.");
        return nombre;
    }
    
    /**
     * Actualiza la lista de dibujos guardados en la vista.
     */

    private void refrescarLista() throws SQLException {
        vista.mostrarDibujos(modelo.listarDibujos());
    }
    
    /**
     * Quita la extensión del nombre de un archivo.
     */

    private String nombreSinExtension(String nombre) {
        int punto = nombre.lastIndexOf('.');
        return punto > 0 ? nombre.substring(0, punto) : nombre;
    }
}
