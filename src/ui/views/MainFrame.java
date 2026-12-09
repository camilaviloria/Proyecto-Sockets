package ui.views;

import client.RedSocialController;
import client.SessionManager;
import client.SocketClient;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import modelo.Usuario;
import ui.components.NavBarPanel;
import ui.theme.InstaTheme;

public class MainFrame extends JFrame {

    private static final String VIEW_LOGIN = "LOGIN";
    private static final String VIEW_FEED = "FEED";
    private static final String VIEW_MENSAJES = "MENSAJES";
    private static final String VIEW_PERFIL = "PERFIL";

    private final SocketClient socketClient;
    private final SessionManager sessionManager;
    private final RedSocialController controller;

    private final NavBarPanel navBar;
    private final CardLayout cardLayout;
    private final JPanel contenedorVistas;

    private final LoginView loginView;
    private final FeedView feedView;
    private final DirectMessagesView messagesView;
    private final ProfileView profileView;

    public MainFrame(String tituloVentana) {
        super(tituloVentana);
        this.socketClient = new SocketClient();
        this.sessionManager = new SessionManager(tituloVentana);
        this.controller = new RedSocialController(socketClient, sessionManager);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(860, 740);
        setMinimumSize(new Dimension(680, 560));
        setLayout(new BorderLayout());
        getContentPane().setBackground(InstaTheme.BG_MAIN);

        navBar = new NavBarPanel();
        navBar.setVisible(false);

        cardLayout = new CardLayout();
        contenedorVistas = new JPanel(cardLayout);
        contenedorVistas.setBackground(InstaTheme.BG_MAIN);

        loginView = new LoginView(controller, this::alIniciarSesion);
        feedView = new FeedView(controller);
        messagesView = new DirectMessagesView(controller);
        profileView = new ProfileView(controller);

        contenedorVistas.add(loginView, VIEW_LOGIN);
        contenedorVistas.add(feedView, VIEW_FEED);
        contenedorVistas.add(messagesView, VIEW_MENSAJES);
        contenedorVistas.add(profileView, VIEW_PERFIL);

        add(navBar, BorderLayout.NORTH);
        add(contenedorVistas, BorderLayout.CENTER);

        configurarEventosNavegacion();
        configurarCierreVentana();

        mostrarVista(VIEW_LOGIN);
    }

    private void configurarEventosNavegacion() {
        navBar.setOnIrFeed(() -> {
            navBar.marcarSeccionActiva(NavBarPanel.Seccion.FEED);
            mostrarVista(VIEW_FEED);
            feedView.cargarFeed();
        });

        navBar.setOnAbrirCrearPost(() -> {
            CreatePostDialog dialog = new CreatePostDialog(this, controller, () -> {
                feedView.cargarFeed();
                profileView.refrescarPerfil();
            });
            dialog.setVisible(true);
        });

        navBar.setOnIrMensajes(() -> {
            navBar.marcarSeccionActiva(NavBarPanel.Seccion.MENSAJES);
            mostrarVista(VIEW_MENSAJES);
            messagesView.refrescarContactosYChat();
        });

        navBar.setOnIrPerfil(() -> {
            navBar.marcarSeccionActiva(NavBarPanel.Seccion.PERFIL);
            mostrarVista(VIEW_PERFIL);
            profileView.refrescarPerfil();
        });

        navBar.setOnRefrescar(() -> {
            feedView.cargarFeed();
            messagesView.refrescarContactosYChat();
            profileView.refrescarPerfil();
        });

        navBar.setOnCerrarSesion(() -> {
            sessionManager.cerrarSesion();
            navBar.setVisible(false);
            mostrarVista(VIEW_LOGIN);
        });
    }

    private void configurarCierreVentana() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                socketClient.desconectar();
            }
        });
    }

    private void alIniciarSesion(Usuario usuario) {
        navBar.setUsuarioActivo(usuario.getUsername(), usuario.getTipoUsuarioId());
        navBar.marcarSeccionActiva(NavBarPanel.Seccion.FEED);
        navBar.setVisible(true);
        setTitle(sessionManager.getEtiquetaVentana() + " — @" + usuario.getUsername());
        mostrarVista(VIEW_FEED);
        feedView.cargarFeed();
        messagesView.refrescarContactosYChat();
        profileView.refrescarPerfil();
    }

    private void mostrarVista(String nombreVista) {
        cardLayout.show(contenedorVistas, nombreVista);
        contenedorVistas.revalidate();
        contenedorVistas.repaint();
    }
}