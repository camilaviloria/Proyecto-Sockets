package ui.views;

import client.RedSocialController;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import modelo.TipoPublicacion;
import ui.theme.InstaTheme;
import ui.theme.UIUtils;

public class CreatePostDialog extends JDialog {

    private final RedSocialController controller;
    private final Runnable onPublicacionCreada;

    private final JComboBox<TipoPostItem> cmbTipo;
    private final JTextField txtUrl;
    private final JTextField txtUbicacion;
    private final JTextArea txtCaption;
    private final JButton btnPublicar;

    private static class TipoPostItem {
        final int id;
        final String nombre;

        TipoPostItem(int id, String nombre) {
            this.id = id;
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return id + " · " + nombre;
        }
    }

    public CreatePostDialog(Frame owner, RedSocialController controller, Runnable onPublicacionCreada) {
        super(owner, "Crear nueva publicación", true);
        this.controller = controller;
        this.onPublicacionCreada = onPublicacionCreada;

        setSize(440, 430);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(InstaTheme.BG_CARD);

        // Cabecera
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(InstaTheme.BG_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, InstaTheme.BORDER_SUBTLE),
                new EmptyBorder(12, 16, 12, 16)
        ));
        JLabel lblTitulo = new JLabel("Nueva publicación");
        lblTitulo.setFont(InstaTheme.FONT_SUBTITLE);
        lblTitulo.setForeground(InstaTheme.TEXT_PRIMARY);
        header.add(lblTitulo, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Formulario
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(InstaTheme.BG_CARD);
        form.setBorder(new EmptyBorder(14, 16, 14, 16));

        cmbTipo = new JComboBox<>(new TipoPostItem[]{
                new TipoPostItem(1, TipoPublicacion.PUBLICACIONES_INDIVIDUALES),
                new TipoPostItem(2, TipoPublicacion.REELS),
                new TipoPostItem(3, TipoPublicacion.HISTORIAS),
                new TipoPostItem(4, TipoPublicacion.PUBLICACIONES_COLABORATIVAS)
        });
        cmbTipo.setFont(InstaTheme.FONT_BODY);
        cmbTipo.setBackground(InstaTheme.BG_INPUT);
        cmbTipo.setForeground(InstaTheme.TEXT_PRIMARY);
        cmbTipo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cmbTipo.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUrl = UIUtils.crearInputEstiloInsta("Ruta de imagen local o URL...");
        JButton btnExaminar = UIUtils.crearBotonSecundario("Archivo");
        btnExaminar.addActionListener(e -> seleccionarArchivoImagen());

        JPanel filaUrl = new JPanel(new BorderLayout(8, 0));
        filaUrl.setOpaque(false);
        filaUrl.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaUrl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        filaUrl.add(txtUrl, BorderLayout.CENTER);
        filaUrl.add(btnExaminar, BorderLayout.EAST);

        txtUbicacion = UIUtils.crearInputEstiloInsta("Ej: Maracaibo, Zulia");
        txtUbicacion.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUbicacion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        txtCaption = new JTextArea(4, 20);
        txtCaption.setFont(InstaTheme.FONT_BODY);
        txtCaption.setForeground(InstaTheme.TEXT_PRIMARY);
        txtCaption.setBackground(InstaTheme.BG_INPUT);
        txtCaption.setLineWrap(true);
        txtCaption.setWrapStyleWord(true);
        txtCaption.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scrollCaption = new JScrollPane(txtCaption);
        scrollCaption.setBorder(BorderFactory.createLineBorder(InstaTheme.BORDER_SUBTLE, 1, true));
        scrollCaption.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollCaption.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        form.add(crearEtiqueta("Tipo de publicación"));
        form.add(Box.createRigidArea(new Dimension(0, 4)));
        form.add(cmbTipo);
        form.add(Box.createRigidArea(new Dimension(0, 10)));

        form.add(crearEtiqueta("URL o ruta de contenido"));
        form.add(Box.createRigidArea(new Dimension(0, 4)));
        form.add(filaUrl);
        form.add(Box.createRigidArea(new Dimension(0, 10)));

        form.add(crearEtiqueta("Ubicación"));
        form.add(Box.createRigidArea(new Dimension(0, 4)));
        form.add(txtUbicacion);
        form.add(Box.createRigidArea(new Dimension(0, 10)));

        form.add(crearEtiqueta("Descripción (Caption)"));
        form.add(Box.createRigidArea(new Dimension(0, 4)));
        form.add(scrollCaption);

        add(form, BorderLayout.CENTER);

        // Pie de modal
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(InstaTheme.BG_CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, InstaTheme.BORDER_SUBTLE));

        JButton btnCancelar = UIUtils.crearBotonSecundario("Cancelar");
        btnCancelar.addActionListener(e -> dispose());

        btnPublicar = UIUtils.crearBotonPrimario("Compartir");
        btnPublicar.addActionListener(e -> publicar());

        footer.add(btnCancelar);
        footer.add(btnPublicar);
        add(footer, BorderLayout.SOUTH);
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(InstaTheme.FONT_TINY);
        lbl.setForeground(InstaTheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void seleccionarArchivoImagen() {
        JFileChooser chooser = new JFileChooser();
        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            if (f != null) {
                txtUrl.setText(f.getAbsolutePath());
            }
        }
    }

    private void publicar() {
        if (!controller.getSessionManager().estaAutenticado()) {
            JOptionPane.showMessageDialog(this, "Debes iniciar sesión primero.");
            return;
        }

        String url = txtUrl.getText().trim();
        String caption = txtCaption.getText().trim();
        String ubicacion = txtUbicacion.getText().trim();
        TipoPostItem tipo = (TipoPostItem) cmbTipo.getSelectedItem();
        int tipoId = tipo != null ? tipo.id : 1;

        if (url.isEmpty() && caption.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ingresa una URL/ruta de contenido o una descripción.",
                    "Campos incompletos",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int usuarioId = controller.getSessionManager().getUsuarioId();
        btnPublicar.setEnabled(false);

        controller.ejecutarAsync(
                () -> controller.crearPublicacion(usuarioId, tipoId, url, caption, ubicacion),
                res -> {
                    btnPublicar.setEnabled(true);
                    if (res.isExito()) {
                        if (onPublicacionCreada != null) {
                            onPublicacionCreada.run();
                        }
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(
                                this,
                                res.getMensaje() != null ? res.getMensaje() : "No se pudo crear la publicación.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
        );
    }
}