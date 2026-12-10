package ui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import modelo.Mensaje;
import ui.theme.InstaTheme;
import ui.theme.UIUtils;

public class ChatBubblePanel extends JPanel {

    public ChatBubblePanel(Mensaje mensaje, boolean esMio) {
        setLayout(new FlowLayout(esMio ? FlowLayout.RIGHT : FlowLayout.LEFT, 8, 2));
        setOpaque(false);

        Color fondoBurbuja = esMio ? InstaTheme.ACCENT_BLUE : InstaTheme.BG_BUBBLE_IN;
        Color textoColor = esMio ? Color.WHITE : InstaTheme.TEXT_PRIMARY;
        Color metaColor = esMio ? new Color(0xE6, 0xF2, 0xFF) : InstaTheme.TEXT_MUTED;

        JPanel burbuja = new JPanel(new BorderLayout(0, 3)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondoBurbuja);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        burbuja.setOpaque(false);
        burbuja.setBorder(new EmptyBorder(8, 12, 8, 12));

        String contenido = mensaje.getContenido() != null ? mensaje.getContenido() : "";
        JLabel lblTexto = new JLabel(
                "<html><div style='max-width: 240px;'>" + escaparHtml(contenido) + "</div></html>");
        lblTexto.setFont(InstaTheme.FONT_BODY);
        lblTexto.setForeground(textoColor);

        String estado = mensaje.getEstado() != null ? " · " + mensaje.getEstado() : "";
        JLabel lblMeta = new JLabel(UIUtils.formatearFecha(mensaje.getFechaEnvio()) + estado);
        lblMeta.setFont(InstaTheme.FONT_TINY);
        lblMeta.setForeground(metaColor);

        burbuja.add(lblTexto, BorderLayout.CENTER);
        burbuja.add(lblMeta, BorderLayout.SOUTH);

        add(burbuja);
    }

    private String escaparHtml(String s) {
        if (s == null)
            return "";
        return s.replace("&", "&").replace("<", "<").replace(">", ">");
    }
}