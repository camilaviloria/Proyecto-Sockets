package ui.theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import modelo.TipoPublicacion;
import modelo.TipoU;

public final class UIUtils {

    private static final Color[] AVATAR_PALETTE = {
            new Color(0xF5, 0x85, 0x29),
            new Color(0xDD, 0x2A, 0x7B),
            new Color(0x81, 0x34, 0xAF),
            new Color(0x51, 0x5B, 0xD4),
            new Color(0x00, 0x95, 0xF6),
            new Color(0x00, 0xA8, 0x89)
    };

    private static final DateTimeFormatter HORA_CORTA = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private UIUtils() {
    }

    public static Color colorAvatarPara(String clave) {
        if (clave == null || clave.isBlank()) {
            return AVATAR_PALETTE[0];
        }
        int hash = Math.abs(clave.toLowerCase().hashCode());
        return AVATAR_PALETTE[hash % AVATAR_PALETTE.length];
    }

    public static String inicialesDe(String texto) {
        if (texto == null || texto.isBlank()) {
            return "?";
        }
        String limpio = texto.trim();
        if (limpio.length() == 1) {
            return limpio.toUpperCase();
        }
        return limpio.substring(0, 2).toUpperCase();
    }

    public static JPanel crearAvatarCircular(String username, int diametro) {
        JPanel avatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color base = colorAvatarPara(username);
                g2.setColor(base);
                g2.fillOval(0, 0, getWidth(), getHeight());

                g2.setColor(InstaTheme.BORDER_SUBTLE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);

                g2.setColor(Color.WHITE);
                int fontSize = Math.max(10, diametro / 3);
                g2.setFont(new Font("SansSerif", Font.BOLD, fontSize));
                String letras = inicialesDe(username);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(letras)) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(letras, x, y);

                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        Dimension dim = new Dimension(diametro, diametro);
        avatar.setPreferredSize(dim);
        avatar.setMinimumSize(dim);
        avatar.setMaximumSize(dim);
        return avatar;
    }

    public static JTextField crearInputEstiloInsta(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(InstaTheme.FONT_BODY);
        field.setForeground(InstaTheme.TEXT_PRIMARY);
        field.setBackground(InstaTheme.BG_INPUT);
        field.setCaretColor(InstaTheme.TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(InstaTheme.BORDER_SUBTLE, 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        field.setToolTipText(placeholder);
        return field;
    }

    public static JButton crearBotonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(InstaTheme.FONT_BODY_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(InstaTheme.ACCENT_BLUE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled())
                    btn.setBackground(InstaTheme.ACCENT_BLUE_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.isEnabled())
                    btn.setBackground(InstaTheme.ACCENT_BLUE);
            }
        });
        return btn;
    }

    public static JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(InstaTheme.FONT_BODY_BOLD);
        btn.setForeground(InstaTheme.TEXT_PRIMARY);
        btn.setBackground(InstaTheme.BG_CARD);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(InstaTheme.BORDER_SUBTLE, 1, true),
                new EmptyBorder(7, 12, 7, 12)));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled())
                    btn.setBackground(InstaTheme.BG_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.isEnabled())
                    btn.setBackground(InstaTheme.BG_CARD);
            }
        });
        return btn;
    }

    public static JButton crearBotonAccionSuave(String texto, Color colorTexto) {
        JButton btn = new JButton(texto);
        btn.setFont(InstaTheme.FONT_BODY_BOLD);
        btn.setForeground(colorTexto);
        btn.setBackground(InstaTheme.BG_CARD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(4, 6, 4, 6));
        return btn;
    }

    public static JScrollPane envolverScrollLimpio(Component comp) {
        JScrollPane scroll = new JScrollPane(comp);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(InstaTheme.BG_MAIN);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    public static String nombreTipoPublicacion(int tipoId) {
        switch (tipoId) {
            case 1:
                return TipoPublicacion.PUBLICACIONES_INDIVIDUALES;
            case 2:
                return TipoPublicacion.REELS;
            case 3:
                return TipoPublicacion.HISTORIAS;
            case 4:
                return TipoPublicacion.PUBLICACIONES_COLABORATIVAS;
            default:
                return "Publicación #" + tipoId;
        } // [cite: 10]
    }

    public static String nombreTipoUsuario(int tipoUsuarioId) {
        switch (tipoUsuarioId) {
            case 1:
                return TipoU.USUARIO_PERSONAL;
            case 2:
                return TipoU.USUARIO_INFLUENCER;
            case 3:
                return TipoU.USUARIO_EMPRESARIAL;
            default:
                return "Tipo #" + tipoUsuarioId;
        } // [cite: 11]
    }

    public static String formatearFecha(LocalDateTime fecha) {
        if (fecha == null) {
            return "Ahora";
        }
        return fecha.format(HORA_CORTA);
    }

    public static BufferedImage cargarImagenSegura(String rutaOUrl) {
        if (rutaOUrl == null || rutaOUrl.isBlank()) {
            return null;
        }
        String limpia = rutaOUrl.trim();
        try {
            if (limpia.startsWith("http://") || limpia.startsWith("https://")) {
                Image img = ImageIO.read(new URL(limpia));
                return convertirABuffered(img);
            }
            File archivo = new File(limpia);
            if (archivo.exists() && archivo.isFile()) {
                Image img = ImageIO.read(archivo);
                return convertirABuffered(img);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static BufferedImage convertirABuffered(Image img) {
        if (img == null)
            return null;
        if (img instanceof BufferedImage)
            return (BufferedImage) img;
        BufferedImage buffered = new BufferedImage(
                Math.max(1, img.getWidth(null)),
                Math.max(1, img.getHeight(null)),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = buffered.createGraphics();
        g2.drawImage(img, 0, 0, null);
        g2.dispose();
        return buffered;
    }

    public static JLabel crearEtiquetaCentrada(String texto, Font fuente, Color color) {
        JLabel lbl = new JLabel(texto, SwingConstants.CENTER);
        lbl.setFont(fuente);
        lbl.setForeground(color);
        return lbl;
    }

    public static void aplicarFondo(Container container, Color color) {
        container.setBackground(color);
    }
}