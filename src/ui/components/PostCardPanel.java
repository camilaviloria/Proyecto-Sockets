package ui.components;

import client.RedSocialController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import modelo.Publicacion;
import modelo.Usuario;
import ui.theme.InstaTheme;
import ui.theme.UIUtils;

public class PostCardPanel extends JPanel {

    private final RedSocialController controller;
    private final Publicacion publicacion;
    private final Runnable onCambioFeed;

    private final JLabel lblLikes;
    private final JButton btnLike;
    private final CommentDrawerPanel commentDrawer;

    private int totalLikes;
    private boolean comentarioAbierto = false;

    public PostCardPanel(
            RedSocialController controller,
            Publicacion publicacion,
            Runnable onCambioFeed
    ) {
        this.controller = controller;
        this.publicacion = publicacion;
        this.onCambioFeed = onCambioFeed;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(InstaTheme.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(InstaTheme.BORDER_SUBTLE, 1, true),
                new EmptyBorder(0, 0, 6, 0)
        ));
        setMaximumSize(new Dimension(InstaTheme.FEED_COLUMN_WIDTH, Integer.MAX_VALUE));

        Usuario autor = controller.buscarUsuarioEnCachePorId(publicacion.getUsuarioId());
        String usernameAutor = (autor != null && autor.getUsername() != null)
                ? autor.getUsername()
                : "usuario_" + publicacion.getUsuarioId();

        // 1. Cabecera del post
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel autorInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        autorInfo.setOpaque(false);
        autorInfo.add(UIUtils.crearAvatarCircular(usernameAutor, 34));

        JPanel textosAutor = new JPanel();
        textosAutor.setLayout(new BoxLayout(textosAutor, BoxLayout.Y_AXIS));
        textosAutor.setOpaque(false);

        JLabel lblUsername = new JLabel(usernameAutor);
        lblUsername.setFont(InstaTheme.FONT_BODY_BOLD);
        lblUsername.setForeground(InstaTheme.TEXT_PRIMARY);

        String sub = UIUtils.nombreTipoPublicacion(publicacion.getTipoPublicacionId());
        if (publicacion.getUbicacion() != null && !publicacion.getUbicacion().isBlank()) {
            sub += " · " + publicacion.getUbicacion();
        }
        JLabel lblSub = new JLabel(sub);
        lblSub.setFont(InstaTheme.FONT_TINY);
        lblSub.setForeground(InstaTheme.TEXT_SECONDARY);

        textosAutor.add(lblUsername);
        textosAutor.add(lblSub);
        autorInfo.add(textosAutor);

        header.add(autorInfo, BorderLayout.WEST);

        JLabel lblFecha = new JLabel(UIUtils.formatearFecha(publicacion.getFechaPublicacion()));
        lblFecha.setFont(InstaTheme.FONT_TINY);
        lblFecha.setForeground(InstaTheme.TEXT_MUTED);
        header.add(lblFecha, BorderLayout.EAST);

        add(header);

        // 2. Contenido visual / multimedia
        add(construirBloqueContenido(publicacion));

        // 3. Barra de acciones
        JPanel acciones = new JPanel(new BorderLayout());
        acciones.setOpaque(false);
        acciones.setBorder(new EmptyBorder(8, 10, 4, 10));

        JPanel izqAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        izqAcciones.setOpaque(false);

        btnLike = UIUtils.crearBotonAccionSuave("♥ Me gusta", InstaTheme.TEXT_PRIMARY);
        JButton btnComentar = UIUtils.crearBotonAccionSuave("💬 Comentar", InstaTheme.TEXT_PRIMARY);
        JButton btnStats = UIUtils.crearBotonAccionSuave("📊 Stats", InstaTheme.TEXT_SECONDARY);

        btnLike.addActionListener(e -> ejecutarDarLike());
        btnComentar.addActionListener(e -> alternarComentarios());
        btnStats.addActionListener(e -> ejecutarVerEstadisticas());

        izqAcciones.add(btnLike);
        izqAcciones.add(btnComentar);
        izqAcciones.add(btnStats);

        acciones.add(izqAcciones, BorderLayout.WEST);

        if (controller.getSessionManager().getUsuarioId() == publicacion.getUsuarioId()) {
            JButton btnEliminar = UIUtils.crearBotonAccionSuave("Eliminar", InstaTheme.ERROR_RED);
            btnEliminar.addActionListener(e -> ejecutarEliminar());
            acciones.add(btnEliminar, BorderLayout.EAST);
        }

        add(acciones);

        // 4. Contador de likes y caption
        JPanel cuerpoTexto = new JPanel();
        cuerpoTexto.setLayout(new BoxLayout(cuerpoTexto, BoxLayout.Y_AXIS));
        cuerpoTexto.setOpaque(false);
        cuerpoTexto.setBorder(new EmptyBorder(0, 14, 6, 14));

        lblLikes = new JLabel("0 me gusta");
        lblLikes.setFont(InstaTheme.FONT_BODY_BOLD);
        lblLikes.setForeground(InstaTheme.TEXT_PRIMARY);
        cuerpoTexto.add(lblLikes);

        if (publicacion.getCaption() != null && !publicacion.getCaption().isBlank()) {
            JLabel lblCaption = new JLabel(
                    "<html><b>" + escaparHtml(usernameAutor) + "</b> "
                            + escaparHtml(publicacion.getCaption()) + "</html>"
            );
            lblCaption.setFont(InstaTheme.FONT_BODY);
            lblCaption.setForeground(InstaTheme.TEXT_PRIMARY);
            lblCaption.setBorder(new EmptyBorder(4, 0, 0, 0));
            cuerpoTexto.add(lblCaption);
        }

        add(cuerpoTexto);

        // 5. Cajón colapsable de comentarios
        commentDrawer = new CommentDrawerPanel(controller, publicacion.getId(), onCambioFeed);
        commentDrawer.setVisible(false);
        add(commentDrawer);

        cargarConteoInicialLikes();
    }

    private JPanel construirBloqueContenido(Publicacion pub) {
        BufferedImage imagen = UIUtils.cargarImagenSegura(pub.getUrlContenido());
        if (imagen != null) {
            JPanel panelImg = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                    int maxW = getWidth();
                    int maxH = getHeight();
                    double escala = Math.min((double) maxW / imagen.getWidth(), (double) maxH / imagen.getHeight());
                    int w = Math.max(1, (int) (imagen.getWidth() * escala));
                    int h = Math.max(1, (int) (imagen.getHeight() * escala));
                    int x = (maxW - w) / 2;
                    int y = (maxH - h) / 2;

                    g2.setColor(new Color(0x12, 0x12, 0x12));
                    g2.fillRect(0, 0, maxW, maxH);
                    g2.drawImage(imagen, x, y, w, h, null);
                    g2.dispose();
                }
            };
            panelImg.setPreferredSize(new Dimension(InstaTheme.FEED_COLUMN_WIDTH, 320));
            panelImg.setMinimumSize(new Dimension(InstaTheme.FEED_COLUMN_WIDTH, 260));
            panelImg.setMaximumSize(new Dimension(InstaTheme.FEED_COLUMN_WIDTH, 360));
            return panelImg;
        }

        // Vista limpia cuando url_contenido es una URL descriptiva o texto de prueba
        JPanel placeholder = new JPanel(new BorderLayout(0, 6));
        placeholder.setBackground(new Color(0xF3, 0xF4, 0xF6));
        placeholder.setBorder(new EmptyBorder(24, 18, 24, 18));
        placeholder.setPreferredSize(new Dimension(InstaTheme.FEED_COLUMN_WIDTH, 160));
        placeholder.setMaximumSize(new Dimension(InstaTheme.FEED_COLUMN_WIDTH, 190));

        JLabel lblTipo = new JLabel(UIUtils.nombreTipoPublicacion(pub.getTipoPublicacionId()).toUpperCase());
        lblTipo.setFont(InstaTheme.FONT_TINY);
        lblTipo.setForeground(InstaTheme.ACCENT_BLUE);

        String urlTexto = (pub.getUrlContenido() != null && !pub.getUrlContenido().isBlank())
                ? pub.getUrlContenido()
                : "Sin URL multimedia adjunta";
        JLabel lblUrl = new JLabel("<html><b>Contenido:</b> " + escaparHtml(urlTexto) + "</html>");
        lblUrl.setFont(InstaTheme.FONT_BODY);
        lblUrl.setForeground(InstaTheme.TEXT_PRIMARY);

        placeholder.add(lblTipo, BorderLayout.NORTH);
        placeholder.add(lblUrl, BorderLayout.CENTER);
        return placeholder;
    }

    private void cargarConteoInicialLikes() {
        controller.ejecutarAsync(
                () -> controller.contarLikes(publicacion.getId()),
                res -> {
                    if (res.isExito() && res.getDatos() != null) {
                        actualizarEtiquetaLikes(res.getDatos());
                    }
                }
        );
    }

    private void ejecutarDarLike() {
        if (!controller.getSessionManager().estaAutenticado()) return;
        btnLike.setEnabled(false);

        int usuarioId = controller.getSessionManager().getUsuarioId();
        controller.ejecutarAsync(
                () -> controller.darLikeYContar(usuarioId, publicacion.getId()),
                res -> {
                    btnLike.setEnabled(true);
                    if (res.isExito()) {
                        btnLike.setForeground(InstaTheme.HEART_RED);
                        if (res.getDatos() != null) {
                            actualizarEtiquetaLikes(res.getDatos());
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, res.getMensaje(), "Like", JOptionPane.WARNING_MESSAGE);
                    }
                }
        );
    }

    private void alternarComentarios() {
        comentarioAbierto = !comentarioAbierto;
        commentDrawer.setVisible(comentarioAbierto);
        if (comentarioAbierto) {
            commentDrawer.refrescarComentarios(controller.getComentariosLocales(publicacion.getId()));
        }
        revalidate();
        repaint();
    }

    private void ejecutarVerEstadisticas() {
        if (!controller.getSessionManager().estaAutenticado()) return;
        int usuarioId = controller.getSessionManager().getUsuarioId();

        controller.ejecutarAsync(
                () -> controller.verEstadisticasPost(publicacion.getId(), usuarioId),
                res -> {
                    if (!res.isExito() || res.getDatos() == null) {
                        JOptionPane.showMessageDialog(
                                this,
                                res.getMensaje() != null ? res.getMensaje() : "No se pudieron obtener estadísticas.",
                                "Estadísticas del Post",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        return;
                    }
                    Map<String, Object> stats = (Map<String, Object>) res.getDatos();
                    String detalle = "Publicación #" + publicacion.getId()
                            + "\nTotal de likes: " + stats.getOrDefault("total_likes", 0)
                            + "\nTotal de comentarios: " + stats.getOrDefault("total_comentarios", 0);
                    JOptionPane.showMessageDialog(this, detalle, "Estadísticas del Post", JOptionPane.INFORMATION_MESSAGE);
                }
        );
    }

    private void ejecutarEliminar() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas eliminar esta publicación?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        int usuarioId = controller.getSessionManager().getUsuarioId();
        controller.ejecutarAsync(
                () -> controller.eliminarPublicacion(publicacion.getId(), usuarioId),
                res -> {
                    if (res.isExito()) {
                        if (onCambioFeed != null) onCambioFeed.run();
                    } else {
                        JOptionPane.showMessageDialog(this, res.getMensaje(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
        );
    }

    private void actualizarEtiquetaLikes(int cantidad) {
        this.totalLikes = Math.max(0, cantidad);
        lblLikes.setText(totalLikes == 1 ? "1 me gusta" : totalLikes + " me gusta");
    }

    private String escaparHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&").replace("<", "<").replace(">", ">");
    }
}