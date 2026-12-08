package ui.views;

import client.RedSocialController;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import modelo.Publicacion;
import ui.components.PostCardPanel;
import ui.theme.InstaTheme;
import ui.theme.UIUtils;

public class FeedView extends JPanel {

    private final RedSocialController controller;
    private final JPanel contenedorPosts;
    private final JLabel lblEstadoFeed;
    private final JButton btnCargarMas;

    private int limiteActual = 15;

    public FeedView(RedSocialController controller) {
        this.controller = controller;

        setLayout(new BorderLayout());
        setBackground(InstaTheme.BG_MAIN);

        JPanel columnaScroll = new JPanel();
        columnaScroll.setLayout(new BoxLayout(columnaScroll, BoxLayout.Y_AXIS));
        columnaScroll.setBackground(InstaTheme.BG_MAIN);
        columnaScroll.setBorder(new EmptyBorder(18, 12, 24, 12));

        // Cabecera del feed
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setMaximumSize(new Dimension(InstaTheme.FEED_COLUMN_WIDTH, 36));
        topBar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitulo = new JLabel("Explorador y Feed");
        lblTitulo.setFont(InstaTheme.FONT_TITLE);
        lblTitulo.setForeground(InstaTheme.TEXT_PRIMARY);

        lblEstadoFeed = new JLabel("");
        lblEstadoFeed.setFont(InstaTheme.FONT_SMALL);
        lblEstadoFeed.setForeground(InstaTheme.TEXT_SECONDARY);

        topBar.add(lblTitulo, BorderLayout.WEST);
        topBar.add(lblEstadoFeed, BorderLayout.EAST);

        columnaScroll.add(topBar);
        columnaScroll.add(Box.createRigidArea(new Dimension(0, 14)));

        // Contenedor de tarjetas
        contenedorPosts = new JPanel();
        contenedorPosts.setLayout(new BoxLayout(contenedorPosts, BoxLayout.Y_AXIS));
        contenedorPosts.setOpaque(false);
        contenedorPosts.setAlignmentX(Component.CENTER_ALIGNMENT);

        columnaScroll.add(contenedorPosts);
        columnaScroll.add(Box.createRigidArea(new Dimension(0, 14)));

        // Pie para cargar más
        JPanel footerFeed = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerFeed.setOpaque(false);
        footerFeed.setMaximumSize(new Dimension(InstaTheme.FEED_COLUMN_WIDTH, 46));
        footerFeed.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnCargarMas = UIUtils.crearBotonSecundario("Cargar más publicaciones");
        btnCargarMas.addActionListener(e -> {
            limiteActual += 10;
            cargarFeed();
        });
        footerFeed.add(btnCargarMas);

        columnaScroll.add(footerFeed);

        // Wrapper para centrar la columna dentro del scroll
        JPanel centrador = new JPanel(new BorderLayout());
        centrador.setBackground(InstaTheme.BG_MAIN);
        centrador.add(columnaScroll, BorderLayout.CENTER);

        add(UIUtils.envolverScrollLimpio(centrador), BorderLayout.CENTER);
    }

    public void cargarFeed() {
        lblEstadoFeed.setText("Actualizando...");
        btnCargarMas.setEnabled(false);

        controller.ejecutarAsync(
                () -> controller.obtenerFeed(limiteActual, 0),
                res -> {
                    btnCargarMas.setEnabled(true);
                    if (!res.isExito() || res.getDatos() == null) {
                        lblEstadoFeed.setText("Sin conexión o error al cargar");
                        return;
                    }

                    List<Publicacion> publicaciones = res.getDatos();
                    precargarAutoresDesconocidos(publicaciones, () -> renderizarPublicaciones(publicaciones));
                }
        );
    }

    private void precargarAutoresDesconocidos(List<Publicacion> publicaciones, Runnable alTerminar) {
        Set<Integer> idsFaltantes = new HashSet<>();
        for (Publicacion p : publicaciones) {
            if (p.getUsuarioId() > 0 && controller.buscarUsuarioEnCachePorId(p.getUsuarioId()) == null) {
                idsFaltantes.add(p.getUsuarioId());
            }
        }

        if (idsFaltantes.isEmpty()) {
            alTerminar.run();
            return;
        }

        // Intentamos resolver usernames conocidos si están en caché o mediante búsqueda si aplica
        alTerminar.run();
    }

    private void renderizarPublicaciones(List<Publicacion> publicaciones) {
        contenedorPosts.removeAll();

        if (publicaciones.isEmpty()) {
            JPanel vacioCard = new JPanel();
            vacioCard.setLayout(new BoxLayout(vacioCard, BoxLayout.Y_AXIS));
            vacioCard.setBackground(InstaTheme.BG_CARD);
            vacioCard.setBorder(new EmptyBorder(32, 24, 32, 24));
            vacioCard.setMaximumSize(new Dimension(InstaTheme.FEED_COLUMN_WIDTH, 130));
            vacioCard.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblVacio = UIUtils.crearEtiquetaCentrada(
                    "No hay publicaciones todavía. ¡Crea la primera con '+ Publicar'!",
                    InstaTheme.FONT_BODY,
                    InstaTheme.TEXT_SECONDARY
            );
            lblVacio.setAlignmentX(Component.CENTER_ALIGNMENT);
            vacioCard.add(lblVacio);

            contenedorPosts.add(vacioCard);
            lblEstadoFeed.setText("0 posts");
        } else {
            lblEstadoFeed.setText(publicaciones.size() + " posts");
            for (Publicacion pub : publicaciones) {
                PostCardPanel card = new PostCardPanel(controller, pub, this::cargarFeed);
                card.setAlignmentX(Component.CENTER_ALIGNMENT);
                contenedorPosts.add(card);
                contenedorPosts.add(Box.createRigidArea(new Dimension(0, 14)));
            }
        }

        contenedorPosts.revalidate();
        contenedorPosts.repaint();
    }
}