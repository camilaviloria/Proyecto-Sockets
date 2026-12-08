package ui.views;

import client.RedSocialController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import modelo.Mensaje;
import modelo.Usuario;
import ui.components.ChatBubblePanel;
import ui.theme.InstaTheme;
import ui.theme.UIUtils;

public class DirectMessagesView extends JPanel {

    private final RedSocialController controller;

    private final DefaultListModel<Usuario> modeloUsuarios;
    private final JList<Usuario> listaUsuarios;
    private final JTextField txtBuscarUsuario;
    private final JButton btnBuscarUsuario;

    private final JLabel lblChatHeader;
    private final JPanel panelMensajes;
    private final JScrollPane scrollMensajes;
    private final JTextField txtMensaje;
    private final JButton btnEnviar;

    private Usuario destinatarioActual;

    public DirectMessagesView(RedSocialController controller) {
        this.controller = controller;

        setLayout(new BorderLayout());
        setBackground(InstaTheme.BG_MAIN);

        JPanel marcoPrincipal = new JPanel(new BorderLayout());
        marcoPrincipal.setBackground(InstaTheme.BG_CARD);
        marcoPrincipal.setBorder(BorderFactory.createLineBorder(InstaTheme.BORDER_SUBTLE, 1, false));

        // --- Columna izquierda: contactos / búsqueda ---
        JPanel panelIzquierdo = new JPanel(new BorderLayout(0, 8));
        panelIzquierdo.setBackground(InstaTheme.BG_CARD);
        panelIzquierdo.setPreferredSize(new Dimension(280, 0));
        panelIzquierdo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, InstaTheme.BORDER_SUBTLE),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JPanel topIzq = new JPanel();
        topIzq.setLayout(new BoxLayout(topIzq, BoxLayout.Y_AXIS));
        topIzq.setOpaque(false);

        JLabel lblInbox = new JLabel("Mensajes Directos");
        lblInbox.setFont(InstaTheme.FONT_SUBTITLE);
        lblInbox.setForeground(InstaTheme.TEXT_PRIMARY);
        lblInbox.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtBuscarUsuario = UIUtils.crearInputEstiloInsta("Buscar username exacto...");
        btnBuscarUsuario = UIUtils.crearBotonSecundario("Buscar");

        JPanel filaBuscar = new JPanel(new BorderLayout(6, 0));
        filaBuscar.setOpaque(false);
        filaBuscar.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaBuscar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        filaBuscar.add(txtBuscarUsuario, BorderLayout.CENTER);
        filaBuscar.add(btnBuscarUsuario, BorderLayout.EAST);

        topIzq.add(lblInbox);
        topIzq.add(Box.createRigidArea(new Dimension(0, 10)));
        topIzq.add(filaBuscar);

        modeloUsuarios = new DefaultListModel<>();
        listaUsuarios = new JList<>(modeloUsuarios);
        listaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaUsuarios.setFont(InstaTheme.FONT_BODY);
        listaUsuarios.setBackground(InstaTheme.BG_CARD);
        listaUsuarios.setForeground(InstaTheme.TEXT_PRIMARY);
        listaUsuarios.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
            row.setBackground(isSelected ? InstaTheme.BG_HOVER : InstaTheme.BG_CARD);
            row.add(UIUtils.crearAvatarCircular(value.getUsername(), 32));
            JLabel lbl = new JLabel("@" + value.getUsername() + " (ID " + value.getId() + ")");
            lbl.setFont(isSelected ? InstaTheme.FONT_BODY_BOLD : InstaTheme.FONT_BODY);
            lbl.setForeground(InstaTheme.TEXT_PRIMARY);
            row.add(lbl);
            return row;
        });

        listaUsuarios.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarDestinatario(listaUsuarios.getSelectedValue());
            }
        });

        Runnable buscarAccion = this::buscarYAgregarUsuario;
        txtBuscarUsuario.addActionListener(e -> buscarAccion.run());
        btnBuscarUsuario.addActionListener(e -> buscarAccion.run());

        JScrollPane scrollUsuarios = new JScrollPane(listaUsuarios);
        scrollUsuarios.setBorder(BorderFactory.createLineBorder(InstaTheme.BORDER_SUBTLE, 1, true));

        panelIzquierdo.add(topIzq, BorderLayout.NORTH);
        panelIzquierdo.add(scrollUsuarios, BorderLayout.CENTER);

        // --- Columna derecha: conversación ---
        JPanel panelDerecho = new JPanel(new BorderLayout());
        panelDerecho.setBackground(InstaTheme.BG_CARD);

        lblChatHeader = new JLabel("Selecciona o busca un usuario para chatear");
        lblChatHeader.setFont(InstaTheme.FONT_SUBTITLE);
        lblChatHeader.setForeground(InstaTheme.TEXT_PRIMARY);
        lblChatHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, InstaTheme.BORDER_SUBTLE),
                new EmptyBorder(14, 16, 14, 16)
        ));

        panelMensajes = new JPanel();
        panelMensajes.setLayout(new BoxLayout(panelMensajes, BoxLayout.Y_AXIS));
        panelMensajes.setBackground(Color.WHITE);
        panelMensajes.setBorder(new EmptyBorder(12, 12, 12, 12));

        scrollMensajes = new JScrollPane(panelMensajes);
        scrollMensajes.setBorder(null);
        scrollMensajes.getVerticalScrollBar().setUnitIncrement(16);

        JPanel barraEnvio = new JPanel(new BorderLayout(8, 0));
        barraEnvio.setBackground(InstaTheme.BG_CARD);
        barraEnvio.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, InstaTheme.BORDER_SUBTLE),
                new EmptyBorder(10, 12, 10, 12)
        ));

        txtMensaje = UIUtils.crearInputEstiloInsta("Escribe un mensaje...");
        btnEnviar = UIUtils.crearBotonPrimario("Enviar");

        Runnable enviarAccion = this::enviarMensajeActual;
        txtMensaje.addActionListener(e -> enviarAccion.run());
        btnEnviar.addActionListener(e -> enviarAccion.run());

        barraEnvio.add(txtMensaje, BorderLayout.CENTER);
        barraEnvio.add(btnEnviar, BorderLayout.EAST);

        panelDerecho.add(lblChatHeader, BorderLayout.NORTH);
        panelDerecho.add(scrollMensajes, BorderLayout.CENTER);
        panelDerecho.add(barraEnvio, BorderLayout.SOUTH);

        marcoPrincipal.add(panelIzquierdo, BorderLayout.WEST);
        marcoPrincipal.add(panelDerecho, BorderLayout.CENTER);

        setBorder(new EmptyBorder(16, 20, 16, 20));
        add(marcoPrincipal, BorderLayout.CENTER);

        // =====================================================================
        // CORRECCIÓN PARA TIEMPO REAL: Escuchar los mensajes que llegan del servidor
        // =====================================================================
        controller.setOnNuevoMensajePushRecibido(msj -> {
            // Si estoy chateando con la persona que me envió el mensaje, refresco la pantalla
            if (destinatarioActual != null && msj.getEmisorId() == destinatarioActual.getId()) {
                refrescarMensajes();
            }
        });

        actualizarEstadoControlesChat();
    }

    public void refrescarContactosYChat() {
        Usuario seleccionadoPrevio = destinatarioActual;
        modeloUsuarios.clear();

        int miId = controller.getSessionManager().getUsuarioId();
        for (Usuario u : controller.getUsuariosConocidos()) {
            if (u.getId() != miId) {
                modeloUsuarios.addElement(u);
            }
        }

        if (seleccionadoPrevio != null) {
            for (int i = 0; i < modeloUsuarios.size(); i++) {
                if (modeloUsuarios.get(i).getId() == seleccionadoPrevio.getId()) {
                    listaUsuarios.setSelectedIndex(i);
                    break;
                }
            }
            refrescarMensajes();
        }
        actualizarEstadoControlesChat();
    }

    private void buscarYAgregarUsuario() {
        String username = txtBuscarUsuario.getText().trim();
        if (username.isEmpty()) {
            return;
        }

        btnBuscarUsuario.setEnabled(false);
        controller.ejecutarAsync(
                () -> controller.obtenerUsuario(username),
                res -> {
                    btnBuscarUsuario.setEnabled(true);
                    if (!res.isExito() || res.getDatos() == null) {
                        JOptionPane.showMessageDialog(
                                this,
                                res.getMensaje() != null ? res.getMensaje() : "Usuario no encontrado.",
                                "Buscar usuario",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        return;
                    }
                    Usuario encontrado = res.getDatos();
                    txtBuscarUsuario.setText("");
                    refrescarContactosYChat();
                    for (int i = 0; i < modeloUsuarios.size(); i++) {
                        if (modeloUsuarios.get(i).getId() == encontrado.getId()) {
                            listaUsuarios.setSelectedIndex(i);
                            break;
                        }
                    }
                    seleccionarDestinatario(encontrado);
                }
        );
    }

    private void seleccionarDestinatario(Usuario usuario) {
        this.destinatarioActual = usuario;
        if (usuario == null) {
            lblChatHeader.setText("Selecciona o busca un usuario para chatear");
        } else {
            lblChatHeader.setText("@" + usuario.getUsername() + " · " + UIUtils.nombreTipoUsuario(usuario.getTipoUsuarioId()));
        }
        actualizarEstadoControlesChat();
        refrescarMensajes();
    }

    public void refrescarMensajes() {
        panelMensajes.removeAll();
        if (destinatarioActual == null) {
            JLabel vacio = UIUtils.crearEtiquetaCentrada(
                    "Busca un usuario por username en la izquierda (ej. el segundo usuario) para iniciar un chat.",
                    InstaTheme.FONT_SMALL,
                    InstaTheme.TEXT_MUTED
            );
            vacio.setAlignmentX(Component.CENTER_ALIGNMENT);
            panelMensajes.add(Box.createVerticalGlue());
            panelMensajes.add(vacio);
            panelMensajes.add(Box.createVerticalGlue());
        } else {
            List<Mensaje> mensajes = controller.getConversacionLocal(destinatarioActual.getId());
            int miId = controller.getSessionManager().getUsuarioId();

            if (mensajes.isEmpty()) {
                JLabel info = new JLabel("Aún no hay mensajes en esta conversación. ¡Envía el primero!");
                info.setFont(InstaTheme.FONT_SMALL);
                info.setForeground(InstaTheme.TEXT_MUTED);
                info.setBorder(new EmptyBorder(8, 8, 8, 8));
                panelMensajes.add(info);
            } else {
                for (Mensaje m : mensajes) {
                    boolean esMio = (m.getEmisorId() == miId);
                    ChatBubblePanel burbuja = new ChatBubblePanel(m, esMio);
                    burbuja.setAlignmentX(Component.LEFT_ALIGNMENT);
                    panelMensajes.add(burbuja);
                }
            }
        }

        panelMensajes.revalidate();
        panelMensajes.repaint();
        javax.swing.SwingUtilities.invokeLater(() -> {
            scrollMensajes.getVerticalScrollBar().setValue(scrollMensajes.getVerticalScrollBar().getMaximum());
        });
    }

    private void enviarMensajeActual() {
        if (destinatarioActual == null || !controller.getSessionManager().estaAutenticado()) {
            return;
        }
        String contenido = txtMensaje.getText().trim();
        if (contenido.isEmpty()) {
            return;
        }

        int emisorId = controller.getSessionManager().getUsuarioId();
        int receptorId = destinatarioActual.getId();

        txtMensaje.setEnabled(false);
        btnEnviar.setEnabled(false);

        controller.ejecutarAsync(
                () -> controller.enviarMensaje(emisorId, receptorId, contenido),
                res -> {
                    txtMensaje.setEnabled(true);
                    btnEnviar.setEnabled(true);
                    if (res.isExito()) {
                        txtMensaje.setText("");
                        refrescarMensajes();
                    } else {
                        JOptionPane.showMessageDialog(
                                this,
                                res.getMensaje() != null ? res.getMensaje() : "No se pudo enviar el mensaje.",
                                "Error al enviar",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
        );
    }

    private void actualizarEstadoControlesChat() {
        boolean habilitado = destinatarioActual != null && controller.getSessionManager().estaAutenticado();
        txtMensaje.setEnabled(habilitado);
        btnEnviar.setEnabled(habilitado);
    }
}