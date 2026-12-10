package ui.components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import ui.theme.InstaTheme;
import ui.theme.UIUtils;

public class NavBarPanel extends JPanel {

    public enum Seccion {
        FEED,
        MENSAJES,
        PERFIL
    }

    private final JLabel lblUsuarioBadge;
    private final JButton btnFeed;
    private final JButton btnCrear;
    private final JButton btnMensajes;
    private final JButton btnPerfil;
    private final JButton btnRefrescar;
    private final JButton btnSalir;

    private Runnable onIrFeed;
    private Runnable onAbrirCrearPost;
    private Runnable onIrMensajes;
    private Runnable onIrPerfil;
    private Runnable onRefrescar;
    private Runnable onCerrarSesion;

    public NavBarPanel() {
        setLayout(new BorderLayout());
        setBackground(InstaTheme.BG_CARD);
        setPreferredSize(new Dimension(0, InstaTheme.NAVBAR_HEIGHT));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, InstaTheme.BORDER_SUBTLE),
                new EmptyBorder(0, 18, 0, 18)));

        // Izquierda: Marca + indicador de sesión de esta ventana
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        izquierda.setOpaque(false);

        JLabel lblMarca = new JLabel("InstaSocket");
        lblMarca.setFont(InstaTheme.FONT_BRAND);
        lblMarca.setForeground(InstaTheme.TEXT_PRIMARY);

        lblUsuarioBadge = new JLabel("@usuario");
        lblUsuarioBadge.setFont(InstaTheme.FONT_SMALL);
        lblUsuarioBadge.setForeground(InstaTheme.TEXT_SECONDARY);
        lblUsuarioBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(InstaTheme.BORDER_SUBTLE, 1, true),
                new EmptyBorder(3, 8, 3, 8)));

        izquierda.add(lblMarca);
        izquierda.add(lblUsuarioBadge);

        // Derecha: Navegación y acciones rápidas
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        derecha.setOpaque(false);

        btnFeed = UIUtils.crearBotonAccionSuave("Inicio", InstaTheme.TEXT_PRIMARY);
        btnCrear = UIUtils.crearBotonPrimario("+ Publicar");
        btnMensajes = UIUtils.crearBotonAccionSuave("Mensajes", InstaTheme.TEXT_PRIMARY);
        btnPerfil = UIUtils.crearBotonAccionSuave("Perfil", InstaTheme.TEXT_PRIMARY);
        btnRefrescar = UIUtils.crearBotonSecundario("Actualizar");
        btnSalir = UIUtils.crearBotonAccionSuave("Salir", InstaTheme.ERROR_RED);

        btnFeed.addActionListener(e -> {
            if (onIrFeed != null)
                onIrFeed.run();
        });
        btnCrear.addActionListener(e -> {
            if (onAbrirCrearPost != null)
                onAbrirCrearPost.run();
        });
        btnMensajes.addActionListener(e -> {
            if (onIrMensajes != null)
                onIrMensajes.run();
        });
        btnPerfil.addActionListener(e -> {
            if (onIrPerfil != null)
                onIrPerfil.run();
        });
        btnRefrescar.addActionListener(e -> {
            if (onRefrescar != null)
                onRefrescar.run();
        });
        btnSalir.addActionListener(e -> {
            if (onCerrarSesion != null)
                onCerrarSesion.run();
        });

        derecha.add(btnFeed);
        derecha.add(btnCrear);
        derecha.add(btnMensajes);
        derecha.add(btnPerfil);
        derecha.add(btnRefrescar);
        derecha.add(btnSalir);

        add(izquierda, BorderLayout.WEST);
        add(derecha, BorderLayout.EAST);
    }

    public void setUsuarioActivo(String username, int tipoUsuarioId) {
        String tagTipo = tipoUsuarioId == 2 ? " [Creador/Influencer]" : "";
        lblUsuarioBadge.setText("@" + username + tagTipo);
    }

    public void marcarSeccionActiva(Seccion seccion) {
        btnFeed.setForeground(seccion == Seccion.FEED ? InstaTheme.ACCENT_BLUE : InstaTheme.TEXT_PRIMARY);
        btnMensajes.setForeground(seccion == Seccion.MENSAJES ? InstaTheme.ACCENT_BLUE : InstaTheme.TEXT_PRIMARY);
        btnPerfil.setForeground(seccion == Seccion.PERFIL ? InstaTheme.ACCENT_BLUE : InstaTheme.TEXT_PRIMARY);
    }

    public void setOnIrFeed(Runnable r) {
        this.onIrFeed = r;
    }

    public void setOnAbrirCrearPost(Runnable r) {
        this.onAbrirCrearPost = r;
    }

    public void setOnIrMensajes(Runnable r) {
        this.onIrMensajes = r;
    }

    public void setOnIrPerfil(Runnable r) {
        this.onIrPerfil = r;
    }

    public void setOnRefrescar(Runnable r) {
        this.onRefrescar = r;
    }

    public void setOnCerrarSesion(Runnable r) {
        this.onCerrarSesion = r;
    }

    public void setOcupado(boolean ocupado) {
        btnRefrescar.setEnabled(!ocupado);
        btnCrear.setEnabled(!ocupado);
    }
}