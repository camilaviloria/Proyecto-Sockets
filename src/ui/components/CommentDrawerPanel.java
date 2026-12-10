package ui.components;

import client.RedSocialController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import modelo.Comentario;
import modelo.Usuario;
import ui.theme.InstaTheme;
import ui.theme.UIUtils;

public class CommentDrawerPanel extends JPanel {

    private final RedSocialController controller;
    private final int publicacionId;
    private final JPanel listaComentariosPanel;
    private final JTextField txtComentario;
    private final JButton btnEnviar;
    private final Runnable onComentarioEnviado;

    public CommentDrawerPanel(
            RedSocialController controller,
            int publicacionId,
            Runnable onComentarioEnviado) {
        this.controller = controller;
        this.publicacionId = publicacionId;
        this.onComentarioEnviado = onComentarioEnviado;

        setLayout(new BorderLayout(0, 8));
        setBackground(InstaTheme.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, InstaTheme.BORDER_SUBTLE),
                new EmptyBorder(10, 12, 10, 12)));

        listaComentariosPanel = new JPanel();
        listaComentariosPanel.setLayout(new BoxLayout(listaComentariosPanel, BoxLayout.Y_AXIS));
        listaComentariosPanel.setOpaque(false);

        JPanel barraInput = new JPanel(new BorderLayout(8, 0));
        barraInput.setOpaque(false);

        txtComentario = UIUtils.crearInputEstiloInsta("Añade un comentario...");
        btnEnviar = UIUtils.crearBotonAccionSuave("Publicar", InstaTheme.ACCENT_BLUE);

        Runnable enviarAccion = this::enviarComentario;
        txtComentario.addActionListener(e -> enviarAccion.run());
        btnEnviar.addActionListener(e -> enviarAccion.run());

        barraInput.add(txtComentario, BorderLayout.CENTER);
        barraInput.add(btnEnviar, BorderLayout.EAST);

        add(listaComentariosPanel, BorderLayout.CENTER);
        add(barraInput, BorderLayout.SOUTH);

        refrescarComentarios(controller.getComentariosLocales(publicacionId));
    }

    public void refrescarComentarios(List<Comentario> comentarios) {
        listaComentariosPanel.removeAll();

        if (comentarios == null || comentarios.isEmpty()) {
            JLabel vacio = new JLabel("Aún no hay comentarios visibles en esta sesión.");
            vacio.setFont(InstaTheme.FONT_SMALL);
            vacio.setForeground(InstaTheme.TEXT_MUTED);
            listaComentariosPanel.add(vacio);
        } else {
            for (Comentario c : comentarios) {
                Usuario autor = controller.buscarUsuarioEnCachePorId(c.getUsuarioId());
                String nombreAutor = (autor != null && autor.getUsername() != null)
                        ? autor.getUsername()
                        : "usuario_" + c.getUsuarioId();

                JLabel item = new JLabel(
                        "<html><b>" + escaparHtml(nombreAutor) + "</b> "
                                + escaparHtml(c.getTexto())
                                + " <font color='#8E8E8E'>(" + UIUtils.formatearFecha(c.getFechaComentario())
                                + ")</font></html>");
                item.setFont(InstaTheme.FONT_SMALL);
                item.setForeground(InstaTheme.TEXT_PRIMARY);
                item.setBorder(new EmptyBorder(2, 0, 2, 0));
                listaComentariosPanel.add(item);
                listaComentariosPanel.add(Box.createRigidArea(new Dimension(0, 2)));
            }
        }

        listaComentariosPanel.revalidate();
        listaComentariosPanel.repaint();
        revalidate();
        repaint();
    }

    private void enviarComentario() {
        String texto = txtComentario.getText().trim();
        if (texto.isEmpty()) {
            return;
        }
        if (!controller.getSessionManager().estaAutenticado()) {
            return;
        }

        int usuarioId = controller.getSessionManager().getUsuarioId();
        txtComentario.setEnabled(false);
        btnEnviar.setEnabled(false);

        controller.ejecutarAsync(
                () -> controller.comentarPublicacion(usuarioId, publicacionId, texto),
                res -> {
                    txtComentario.setEnabled(true);
                    btnEnviar.setEnabled(true);
                    if (res.isExito()) {
                        txtComentario.setText("");
                        refrescarComentarios(controller.getComentariosLocales(publicacionId));
                        if (onComentarioEnviado != null) {
                            onComentarioEnviado.run();
                        }
                    }
                });
    }

    private String escaparHtml(String s) {
        if (s == null)
            return "";
        return s.replace("&", "&").replace("<", "<").replace(">", ">");
    }
}