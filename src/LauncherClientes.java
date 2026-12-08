import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ui.views.MainFrame;

public class LauncherClientes {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            Rectangle bounds = GraphicsEnvironment
                    .getLocalGraphicsEnvironment()
                    .getMaximumWindowBounds();

            int mitadAncho = Math.max(680, bounds.width / 2);
            int alto = Math.min(bounds.height, 760);

            MainFrame cliente1 = new MainFrame("Cliente 1 — Usuario A");
            cliente1.setSize(mitadAncho, alto);
            cliente1.setLocation(bounds.x, bounds.y);
            cliente1.setVisible(true);

            MainFrame cliente2 = new MainFrame("Cliente 2 — Usuario B");
            cliente2.setSize(mitadAncho, alto);
            cliente2.setLocation(bounds.x + mitadAncho, bounds.y);
            cliente2.setVisible(true);
        });
    }
}