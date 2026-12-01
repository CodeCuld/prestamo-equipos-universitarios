package pe.unaj.pryprestamoequipos;

import pe.unaj.pryprestamoequipos.ui.FrmPrincipal;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::abrirVentana);
    }

    private static void abrirVentana() {
        // El estilo de Swing conserva los colores de la interfaz en distintos sistemas.
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ex) {
            System.err.println(ex.getMessage());
        }
        UIManager.put("OptionPane.okButtonText", "Aceptar");
        UIManager.put("OptionPane.yesButtonText", "Sí");
        UIManager.put("OptionPane.noButtonText", "No");

        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        JFrame ventana = new JFrame("UNAJ | Préstamo de equipos");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setContentPane(new FrmPrincipal());
        ventana.setMinimumSize(new Dimension(Math.min(520, pantalla.width), Math.min(450, pantalla.height)));
        ventana.setSize(Math.min(1160, pantalla.width), Math.min(760, pantalla.height));
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }
}
