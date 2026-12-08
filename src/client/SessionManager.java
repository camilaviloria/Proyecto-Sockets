package client;

import modelo.Usuario;

public class SessionManager {
    private Usuario usuarioActual;
    private String etiquetaVentana;

    public SessionManager() {
        this("Cliente");
    }

    public SessionManager(String etiquetaVentana) {
        this.etiquetaVentana = etiquetaVentana;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public void iniciarSesion(Usuario usuario) {
        this.usuarioActual = usuario;
    }

    public void cerrarSesion() {
        this.usuarioActual = null;
    }

    public boolean estaAutenticado() {
        return usuarioActual != null;
    }

    public int getUsuarioId() {
        return usuarioActual != null ? usuarioActual.getId() : -1;
    }

    public String getUsername() {
        return usuarioActual != null ? usuarioActual.getUsername() : "Invitado";
    }

    public String getEtiquetaVentana() {
        return etiquetaVentana;
    }

    public void setEtiquetaVentana(String etiquetaVentana) {
        this.etiquetaVentana = etiquetaVentana;
    }
}