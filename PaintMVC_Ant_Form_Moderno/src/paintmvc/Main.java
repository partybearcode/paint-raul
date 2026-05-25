package paintmvc;

import paintmvc.controlador.ControladorPaint;
import paintmvc.modelo.Modelo;
import paintmvc.vista.FrmPaint;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
                UIManager.put("control", new Color(245, 247, 251));
                UIManager.put("nimbusBase", new Color(37, 99, 235));
                UIManager.put("nimbusBlueGrey", new Color(222, 226, 235));
                UIManager.put("nimbusFocus", new Color(59, 130, 246));
                UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
            } catch (Exception ignored) {
                // Si Nimbus no está disponible, Java usará el LookAndFeel por defecto.
            }

            // Cambia usuario/clave según tu MySQL o MariaDB local.
            Modelo modelo = new Modelo("jdbc:mysql://localhost:3306/", "root", "");
            FrmPaint vista = new FrmPaint();
            ControladorPaint controlador = new ControladorPaint(modelo, vista);
            controlador.iniciar();
        });
    }
}
