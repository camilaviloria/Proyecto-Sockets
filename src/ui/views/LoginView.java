package ui.views;

import client.RedSocialController;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import modelo.TipoU;
import modelo.Usuario;
import ui.theme.InstaTheme;
import ui.theme.UIUtils;

public class LoginView extends JPanel {

    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_REGISTER = "REGISTER";

    private final RedSocialController controller;
    private final Consumer<Usuario> onLoginExitoso;

    private final CardLayout cardLayout;
    private final JPanel tarjetasAuth;

    // Controles Login
    private final JTextField txtLoginUser;
    private final JPasswordField txtLoginPass;
    private final JButton btnLogin;
    private final JLabel lblLoginEstado;

    // Controles Registro
    private final JTextField txtRegUser;
    private final JTextField txtRegEmail;
    private final JPasswordField txtRegPass;
    private final JComboBox<TipoItem> cmbTipoUsuario;
    private final JButton btnRegistrar;
    private final JLabel lblRegEstado;

    private static class TipoItem {
        final int id;
        final String label;

        TipoItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public LoginView(RedSocialController controller, Consumer<Usuario> onLoginExitoso) {
        this.controller = controller;
        this.onLoginExitoso = onLoginExitoso;

        setLayout(new GridBagLayout());
        setBackground(InstaTheme.BG_MAIN);

        JPanel columnaCentral = new JPanel();
        columnaCentral.setLayout(new BoxLayout(columnaCentral, BoxLayout.Y_AXIS));
        columnaCentral.setOpaque(false);
        columnaCentral.setPreferredSize(new Dimension(360, 520));

        cardLayout = new CardLayout();
        tarjetasAuth = new JPanel(cardLayout);
        tarjetasAuth.setOpaque(false);

        // --- Tarjeta LOGIN ---
        JPanel panelLoginCard = crearTarjetaBase();
        JLabel marcaLogin = UIUtils.crearEtiquetaCentrada("InstaSocket", InstaTheme.FONT_BRAND, InstaTheme.TEXT_PRIMARY);
        marcaLogin.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLogin = UIUtils.crearEtiquetaCentrada(
                controller.getSessionManager().getEtiquetaVentana(),
                InstaTheme.FONT_SMALL,
                InstaTheme.TEXT_SECONDARY
        );
        subLogin.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtLoginUser = UIUtils.crearInputEstiloInsta("Nombre de usuario");
        txtLoginPass = new JPasswordField();
        estilizarPassword(txtLoginPass);

        btnLogin = UIUtils.crearBotonPrimario("Iniciar sesión");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        lblLoginEstado = UIUtils.crearEtiquetaCentrada(" ", InstaTheme.FONT_SMALL, InstaTheme.ERROR_RED);
        lblLoginEstado.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelLoginCard.add(marcaLogin);
        panelLoginCard.add(Box.createRigidArea(new Dimension(0, 4)));
        panelLoginCard.add(subLogin);
        panelLoginCard.add(Box.createRigidArea(new Dimension(0, 20)));
        panelLoginCard.add(crearCampoConEtiqueta("Usuario", txtLoginUser));
        panelLoginCard.add(Box.createRigidArea(new Dimension(0, 10)));
        panelLoginCard.add(crearCampoConEtiqueta("Contraseña", txtLoginPass));
        panelLoginCard.add(Box.createRigidArea(new Dimension(0, 16)));
        panelLoginCard.add(btnLogin);
        panelLoginCard.add(Box.createRigidArea(new Dimension(0, 10)));
        panelLoginCard.add(lblLoginEstado);

        JPanel panelCambioARegistro = crearTarjetaAlterna(
                "¿No tienes cuenta?",
                "Regístrate",
                () -> {
                    limpiarMensajes();
                    cardLayout.show(tarjetasAuth, CARD_REGISTER);
                }
        );

        JPanel wrapperLogin = new JPanel();
        wrapperLogin.setLayout(new BoxLayout(wrapperLogin, BoxLayout.Y_AXIS));
        wrapperLogin.setOpaque(false);
        wrapperLogin.add(panelLoginCard);
        wrapperLogin.add(Box.createRigidArea(new Dimension(0, 10)));
        wrapperLogin.add(panelCambioARegistro);

        // --- Tarjeta REGISTRO ---
        JPanel panelRegCard = crearTarjetaBase();
        JLabel marcaReg = UIUtils.crearEtiquetaCentrada("InstaSocket", InstaTheme.FONT_BRAND, InstaTheme.TEXT_PRIMARY);
        marcaReg.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subReg = UIUtils.crearEtiquetaCentrada("Crea tu cuenta para interactuar", InstaTheme.FONT_SMALL, InstaTheme.TEXT_SECONDARY);
        subReg.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtRegUser = UIUtils.crearInputEstiloInsta("Ej: camila_dev");
        txtRegEmail = UIUtils.crearInputEstiloInsta("Ej: camila@correo.com");
        txtRegPass = new JPasswordField();
        estilizarPassword(txtRegPass);

        cmbTipoUsuario = new JComboBox<>(new TipoItem[]{
                new TipoItem(1, "1 · " + TipoU.USUARIO_PERSONAL),
                new TipoItem(2, "2 · " + TipoU.USUARIO_INFLUENCER),
                new TipoItem(3, "3 · " + TipoU.USUARIO_EMPRESARIAL)
        });
        cmbTipoUsuario.setFont(InstaTheme.FONT_BODY);
        cmbTipoUsuario.setBackground(InstaTheme.BG_INPUT);
        cmbTipoUsuario.setForeground(InstaTheme.TEXT_PRIMARY);
        cmbTipoUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        btnRegistrar = UIUtils.crearBotonPrimario("Crear cuenta");
        btnRegistrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        lblRegEstado = UIUtils.crearEtiquetaCentrada(" ", InstaTheme.FONT_SMALL, InstaTheme.ERROR_RED);
        lblRegEstado.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelRegCard.add(marcaReg);
        panelRegCard.add(Box.createRigidArea(new Dimension(0, 4)));
        panelRegCard.add(subReg);
        panelRegCard.add(Box.createRigidArea(new Dimension(0, 16)));
        panelRegCard.add(crearCampoConEtiqueta("Usuario", txtRegUser));
        panelRegCard.add(Box.createRigidArea(new Dimension(0, 8)));
        panelRegCard.add(crearCampoConEtiqueta("Correo electrónico", txtRegEmail));
        panelRegCard.add(Box.createRigidArea(new Dimension(0, 8)));
        panelRegCard.add(crearCampoConEtiqueta("Contraseña", txtRegPass));
        panelRegCard.add(Box.createRigidArea(new Dimension(0, 8)));
        panelRegCard.add(crearCampoConEtiqueta("Tipo de cuenta", cmbTipoUsuario));
        panelRegCard.add(Box.createRigidArea(new Dimension(0, 14)));
        panelRegCard.add(btnRegistrar);
        panelRegCard.add(Box.createRigidArea(new Dimension(0, 8)));
        panelRegCard.add(lblRegEstado);

        JPanel panelCambioALogin = crearTarjetaAlterna(
                "¿Ya tienes cuenta?",
                "Inicia sesión",
                () -> {
                    limpiarMensajes();
                    cardLayout.show(tarjetasAuth, CARD_LOGIN);
                }
        );

        JPanel wrapperReg = new JPanel();
        wrapperReg.setLayout(new BoxLayout(wrapperReg, BoxLayout.Y_AXIS));
        wrapperReg.setOpaque(false);
        wrapperReg.add(panelRegCard);
        wrapperReg.add(Box.createRigidArea(new Dimension(0, 10)));
        wrapperReg.add(panelCambioALogin);

        tarjetasAuth.add(wrapperLogin, CARD_LOGIN);
        tarjetasAuth.add(wrapperReg, CARD_REGISTER);

        columnaCentral.add(tarjetasAuth);
        add(columnaCentral);

        // Eventos
        Runnable accionLogin = this::intentarLogin;
        txtLoginUser.addActionListener(e -> accionLogin.run());
        txtLoginPass.addActionListener(e -> accionLogin.run());
        btnLogin.addActionListener(e -> accionLogin.run());

        btnRegistrar.addActionListener(e -> intentarRegistro());
    }

    private JPanel crearTarjetaBase() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(InstaTheme.BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(InstaTheme.BORDER_SUBTLE, 1, true),
                new EmptyBorder(24, 28, 22, 28)
        ));
        return p;
    }

    private JPanel crearTarjetaAlterna(String texto, String accionTexto, Runnable accion) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 12));
        p.setBackground(InstaTheme.BG_CARD);
        p.setBorder(BorderFactory.createLineBorder(InstaTheme.BORDER_SUBTLE, 1, true));

        JLabel lbl = new JLabel(texto);
        lbl.setFont(InstaTheme.FONT_SMALL);
        lbl.setForeground(InstaTheme.TEXT_PRIMARY);

        JButton btn = UIUtils.crearBotonAccionSuave(accionTexto, InstaTheme.ACCENT_BLUE);
        btn.addActionListener(e -> accion.run());

        p.add(lbl);
        p.add(btn);
        return p;
    }

    private JPanel crearCampoConEtiqueta(String etiqueta, Component input) {
        JPanel grupo = new JPanel();
        grupo.setLayout(new BoxLayout(grupo, BoxLayout.Y_AXIS));
        grupo.setOpaque(false);
        grupo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(InstaTheme.FONT_TINY);
        lbl.setForeground(InstaTheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (input instanceof JComponent) {
            ((javax.swing.JComponent) input).setAlignmentX(Component.LEFT_ALIGNMENT);
            ((javax.swing.JComponent) input).setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        }

        grupo.add(lbl);
        grupo.add(Box.createRigidArea(new Dimension(0, 4)));
        grupo.add(input);
        return grupo;
    }

    private void estilizarPassword(JPasswordField pass) {
        pass.setFont(InstaTheme.FONT_BODY);
        pass.setForeground(InstaTheme.TEXT_PRIMARY);
        pass.setBackground(InstaTheme.BG_INPUT);
        pass.setCaretColor(InstaTheme.TEXT_PRIMARY);
        pass.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(InstaTheme.BORDER_SUBTLE, 1, true),
                new EmptyBorder(7, 10, 7, 10)
        ));
    }

    private void intentarLogin() {
        String user = txtLoginUser.getText().trim();
        String pass = new String(txtLoginPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            mostrarErrorLogin("Completa tu usuario y contraseña.");
            return;
        }

        btnLogin.setEnabled(false);
        lblLoginEstado.setForeground(InstaTheme.TEXT_SECONDARY);
        lblLoginEstado.setText("Conectando...");

        controller.ejecutarAsync(
                () -> controller.login(user, pass),
                res -> {
                    btnLogin.setEnabled(true);
                    if (res.isExito() && res.getDatos() != null) {
                        lblLoginEstado.setText(" ");
                        txtLoginPass.setText("");
                        if (onLoginExitoso != null) {
                            onLoginExitoso.accept(res.getDatos());
                        }
                    } else {
                        mostrarErrorLogin(res.getMensaje() != null ? res.getMensaje() : "Credenciales inválidas.");
                    }
                }
        );
    }

    private void intentarRegistro() {
        String user = txtRegUser.getText().trim();
        String email = txtRegEmail.getText().trim();
        String pass = new String(txtRegPass.getPassword());
        TipoItem tipo = (TipoItem) cmbTipoUsuario.getSelectedItem();
        int tipoId = tipo != null ? tipo.id : 1;

        if (user.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            mostrarErrorRegistro("Completa usuario, correo y contraseña.");
            return;
        }

        btnRegistrar.setEnabled(false);
        lblRegEstado.setForeground(InstaTheme.TEXT_SECONDARY);
        lblRegEstado.setText("Registrando cuenta...");

        controller.ejecutarAsync(
                () -> controller.registrarUsuario(user, email, pass, tipoId),
                res -> {
                    btnRegistrar.setEnabled(true);
                    if (res.isExito()) {
                        lblRegEstado.setForeground(InstaTheme.SUCCESS_GREEN);
                        lblRegEstado.setText("Cuenta creada. Ya puedes iniciar sesión.");
                        txtLoginUser.setText(user);
                        txtLoginPass.setText("");
                        txtRegPass.setText("");
                        cardLayout.show(tarjetasAuth, CARD_LOGIN);
                    } else {
                        mostrarErrorRegistro(res.getMensaje() != null ? res.getMensaje() : "No se pudo registrar.");
                    }
                }
        );
    }

    private void mostrarErrorLogin(String msg) {
        lblLoginEstado.setForeground(InstaTheme.ERROR_RED);
        lblLoginEstado.setText(msg);
    }

    private void mostrarErrorRegistro(String msg) {
        lblRegEstado.setForeground(InstaTheme.ERROR_RED);
        lblRegEstado.setText(msg);
    }

    private void limpiarMensajes() {
        lblLoginEstado.setText(" ");
        lblRegEstado.setText(" ");
    }
}