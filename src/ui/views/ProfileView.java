package ui.views;

import client.RedSocialController;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import modelo.Publicacion;
import modelo.Usuario;
import ui.components.PostCardPanel;
import ui.theme.InstaTheme;
import ui.theme.UIUtils;

public class ProfileView extends JPanel {

    private final RedSocialController controller;
    private final JPanel headerCard;
    private final JPanel listaMisPosts;

    public ProfileView(RedSocialController controller) {
        this.controller = controller;

        setLayout(new BorderLayout());
        setBackground(InstaTheme.BG_MAIN);

        JPanel columna = new JPanel();
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
        columna.setBackground(InstaTheme.BG_MAIN);
        columna.setBorder(new EmptyBorder(20, 14, 24, 14));

        headerCard = new JPanel(new BorderLayout(16, 0));
        headerCard.setBackground(InstaTheme.BG_CARD);
        headerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(InstaTheme.BORDER_SUBTLE, 1, true),
                new EmptyBorder(20, 22, 20, 22)
        ));
        headerCard.setMaximumSize(new Dimension(InstaTheme.FEED_COLUMN_WIDTH + 80, 180));
        headerCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        listaMisPosts = new JPanel();
        listaMisPosts.setLayout(new BoxLayout(listaMisPosts, BoxLayout.Y_AXIS));
        listaMisPosts.setOpaque(false);
        listaMisPosts.setAlignmentX(Component.CENTER_ALIGNMENT);

        columna.add(headerCard);
        columna.add(Box.createRigidArea(new Dimension(0, 16)));
        columna.add(listaMisPosts);

        JPanel centrador = new JPanel(new BorderLayout());
        centrador.setBackground(InstaTheme.BG_MAIN);
        centrador.add(columna, BorderLayout.CENTER);

        add(UIUtils.envolverScrollLimpio(centrador), BorderLayout.CENTER);
    }

    public void refrescarPerfil() {
        Usuario u = controller.getSessionManager().getUsuarioActual();
        headerCard.removeAll();
        listaMisPosts.removeAll();

        if (u == null) {
            headerCard.add(UIUtils.crearEtiquetaCentrada(
                    "No hay sesion activa.",
                    InstaTheme.FONT_BODY,
                    InstaTheme.TEXT_SECONDARY
            ), BorderLayout.CENTER);
            revalidate();
            repaint();
            return;
        }

        headerCard.add(UIUtils.crearAvatarCircular(u.getUsername(), 72), BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JPanel filaNombre = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaNombre.setOpaque(false);
        filaNombre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("@" + u.getUsername());
        lblUser.setFont(InstaTheme.FONT_TITLE);
        lblUser.setForeground(InstaTheme.TEXT_PRIMARY);

        JLabel lblRol = new JLabel(UIUtils.nombreTipoUsuario(u.getTipoUsuarioId()));
        lblRol.setFont(InstaTheme.FONT_SMALL);
        lblRol.setForeground(InstaTheme.ACCENT_BLUE);

        // NUEVO: Boton para editar la biografia
        JButton btnEditarBio = UIUtils.crearBotonAccionSuave("Editar Bio", InstaTheme.ACCENT_BLUE);
        btnEditarBio.addActionListener(e -> editarBiografia(u));

        filaNombre.add(lblUser);
        filaNombre.add(lblRol);
        filaNombre.add(btnEditarBio);

        JLabel lblEmail = new JLabel("Correo: " + (u.getEmail() != null ? u.getEmail() : "-"));
        lblEmail.setFont(InstaTheme.FONT_SMALL);
        lblEmail.setForeground(InstaTheme.TEXT_SECONDARY);
        lblEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        String bioTexto = (u.getBiografia() != null && !u.getBiografia().isBlank())
                ? u.getBiografia()
                : "Sin biografia registrada";
        JLabel lblBio = new JLabel("Bio: " + bioTexto);
        lblBio.setFont(InstaTheme.FONT_BODY);
        lblBio.setForeground(InstaTheme.TEXT_PRIMARY);
        lblBio.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(filaNombre);
        info.add(Box.createRigidArea(new Dimension(0, 4)));
        info.add(lblEmail);
        info.add(Box.createRigidArea(new Dimension(0, 4)));
        info.add(lblBio);

        headerCard.add(info, BorderLayout.CENTER);

        // Cargar las publicaciones del usuario
        controller.ejecutarAsync(
                () -> controller.obtenerFeed(50, 0),
                res -> {
                    listaMisPosts.removeAll();
                    List<Publicacion> propias = new ArrayList<>();
                    if (res.isExito() && res.getDatos() != null) {
                        for (Publicacion p : res.getDatos()) {
                            if (p.getUsuarioId() == u.getId()) {
                                propias.add(p);
                            }
                        }
                    }

                    JLabel lblSeccion = new JLabel("Mis publicaciones (" + propias.size() + ")");
                    lblSeccion.setFont(InstaTheme.FONT_SUBTITLE);
                    lblSeccion.setForeground(InstaTheme.TEXT_PRIMARY);
                    lblSeccion.setAlignmentX(Component.CENTER_ALIGNMENT);
                    lblSeccion.setMaximumSize(new Dimension(InstaTheme.FEED_COLUMN_WIDTH, 28));
                    listaMisPosts.add(lblSeccion);
                    listaMisPosts.add(Box.createRigidArea(new Dimension(0, 10)));

                    if (propias.isEmpty()) {
                        JLabel vacio = UIUtils.crearEtiquetaCentrada(
                                "Aun no has creado publicaciones.",
                                InstaTheme.FONT_SMALL,
                                InstaTheme.TEXT_MUTED
                        );
                        vacio.setAlignmentX(Component.CENTER_ALIGNMENT);
                        listaMisPosts.add(vacio);
                    } else {
                        for (Publicacion p : propias) {
                            PostCardPanel card = new PostCardPanel(controller, p, this::refrescarPerfil);
                            card.setAlignmentX(Component.CENTER_ALIGNMENT);
                            listaMisPosts.add(card);
                            listaMisPosts.add(Box.createRigidArea(new Dimension(0, 14)));
                        }
                    }

                    listaMisPosts.revalidate();
                    listaMisPosts.repaint();
                }
        );

        headerCard.revalidate();
        headerCard.repaint();
    }

    // NUEVO METODO: Dialogo para editar la biografia
           private void editarBiografia(Usuario u) {
        String nuevaBio = JOptionPane.showInputDialog(
                this,
                "Escribe tu nueva biografia:",
                u.getBiografia() != null ? u.getBiografia() : ""
        );

        if (nuevaBio != null && !nuevaBio.trim().isEmpty()) {
            // AQUÍ ESTÁ LA CORRECCIÓN: Ponemos <Void> antes de ejecutarAsync
            controller.<Void>ejecutarAsync(
                    () -> controller.actualizarBiografia(u.getUsername(), nuevaBio.trim()),
                    res -> {
                        if (res.isExito()) {
                            u.setBiografia(nuevaBio.trim());
                            JOptionPane.showMessageDialog(this, "Biografia actualizada con exito.");
                            refrescarPerfil();
                        } else {
                            JOptionPane.showMessageDialog(
                                    this,
                                    "Error: " + res.getMensaje(),
                                    "Error al actualizar",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    }
            );
        }
    }
}