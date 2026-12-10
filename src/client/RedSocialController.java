package client;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import modelo.Comentario;
import modelo.Mensaje;
import modelo.Publicacion;
import modelo.Usuario;
import protocolo.Accion;
import protocolo.Response;

public class RedSocialController {

    public static class ResultadoOperacion<T> {
        private final boolean exito;
        private final String mensaje;
        private final T datos;

        public ResultadoOperacion(boolean exito, String mensaje, T datos) {
            this.exito = exito;
            this.mensaje = mensaje;
            this.datos = datos;
        }

        public static <T> ResultadoOperacion<T> ok(String mensaje, T datos) {
            return new ResultadoOperacion<>(true, mensaje, datos);
        }

        public static <T> ResultadoOperacion<T> error(String mensaje) {
            return new ResultadoOperacion<>(false, mensaje, null);
        }

        public boolean isExito() {
            return exito;
        }

        public String getMensaje() {
            return mensaje;
        }

        public T getDatos() {
            return datos;
        }
    }

    private final SocketClient socketClient;
    private final SessionManager sessionManager;

    private final Map<Integer, Usuario> usuariosPorId = new ConcurrentHashMap<>();
    private final Map<String, Usuario> usuariosPorUsername = new ConcurrentHashMap<>();
    private final Map<Integer, List<Comentario>> comentariosPorPublicacion = new ConcurrentHashMap<>();
    private final List<Mensaje> historialMensajesLocal = Collections.synchronizedList(new ArrayList<>());

    public RedSocialController(SocketClient socketClient, SessionManager sessionManager) {
        this.socketClient = socketClient;
        this.sessionManager = sessionManager;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public SocketClient getSocketClient() {
        return socketClient;
    }

    public void registrarUsuarioLocalEnCache(Usuario u) {
        if (u == null)
            return;
        if (u.getId() > 0) {
            usuariosPorId.put(u.getId(), u);
        }
        if (u.getUsername() != null && !u.getUsername().isBlank()) {
            usuariosPorUsername.put(u.getUsername().toLowerCase(), u);
        }
    }

    public Usuario buscarUsuarioEnCachePorId(int id) {
        return usuariosPorId.get(id);
    }

    public List<Usuario> getUsuariosConocidos() {
        Map<Integer, Usuario> unicos = new LinkedHashMap<>();
        for (Usuario u : usuariosPorId.values()) {
            unicos.put(u.getId(), u);
        }
        List<Usuario> lista = new ArrayList<>(unicos.values());
        lista.sort(Comparator.comparing(u -> u.getUsername() != null ? u.getUsername().toLowerCase() : ""));
        return lista;
    }

    public List<Comentario> getComentariosLocales(int publicacionId) {
        List<Comentario> lista = comentariosPorPublicacion.get(publicacionId);
        return lista != null ? new ArrayList<>(lista) : new ArrayList<>();
    }

    public List<Mensaje> getConversacionLocal(int otroUsuarioId) {
        int miId = sessionManager.getUsuarioId();
        List<Mensaje> resultado = new ArrayList<>();
        synchronized (historialMensajesLocal) {
            for (Mensaje m : historialMensajesLocal) {
                boolean entreAmbos = (m.getEmisorId() == miId && m.getReceptorId() == otroUsuarioId) ||
                        (m.getEmisorId() == otroUsuarioId && m.getReceptorId() == miId);
                if (entreAmbos) {
                    resultado.add(m);
                }
            }
        }
        return resultado;
    }

    public ResultadoOperacion<Usuario> login(String username, String password) {
        JsonObject data = new JsonObject();
        data.addProperty("username", username);
        data.addProperty("password", password);

        Response res = socketClient.enviar(Accion.LOGIN, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }

        Usuario usuario = socketClient.convertirRespuesta(res, Usuario.class);
        if (usuario == null) {
            return ResultadoOperacion.error("No se pudo interpretar el usuario recibido.");
        }

        sessionManager.iniciarSesion(usuario);
        registrarUsuarioLocalEnCache(usuario);

        return ResultadoOperacion.ok(res.getMensaje(), usuario);
    }

    public ResultadoOperacion<Void> registrarUsuario(String username, String email, String password,
            int tipoUsuarioId) {
        JsonObject data = new JsonObject();
        data.addProperty("username", username);
        data.addProperty("email", email);
        data.addProperty("password", password);
        data.addProperty("tipo_usuario_id", tipoUsuarioId);

        Response res = socketClient.enviar(Accion.REGISTRAR_USUARIO, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }
        return ResultadoOperacion.ok(res.getMensaje(), null);
    }

    public ResultadoOperacion<Usuario> obtenerUsuario(String username) {
        JsonObject data = new JsonObject();
        data.addProperty("username", username);

        Response res = socketClient.enviar(Accion.OBTENER_USUARIO, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }

        Usuario usuario = socketClient.convertirRespuesta(res, Usuario.class);
        if (usuario != null) {
            usuariosPorId.put(usuario.getId(), usuario);
            usuariosPorUsername.put(usuario.getUsername().toLowerCase(), usuario);
        }
        return ResultadoOperacion.ok(res.getMensaje(), usuario);
    }

    public ResultadoOperacion<Void> actualizarBiografia(String username, String biografia) {
        JsonObject data = new JsonObject();
        data.addProperty("username", username);
        data.addProperty("biografia", biografia);

        Response res = socketClient.enviar(Accion.ACTUALIZAR_BIOGRAFIA, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }
        return ResultadoOperacion.ok(res.getMensaje(), null);
    }

    public ResultadoOperacion<List<Publicacion>> obtenerFeed(int limite, int offset) {
        JsonObject data = new JsonObject();
        data.addProperty("limite", limite);
        data.addProperty("offset", offset);

        Response res = socketClient.enviar(Accion.OBTENER_FEED, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }

        List<Publicacion> feed = socketClient.convertirRespuesta(res, new TypeToken<List<Publicacion>>() {
        });

        if (feed != null) {
            for (Publicacion p : feed) {
                if (p.getUsernameAutor() != null && p.getUsuarioId() > 0) {
                    Usuario autor = new Usuario();
                    autor.setId(p.getUsuarioId());
                    autor.setUsername(p.getUsernameAutor());
                    usuariosPorId.put(p.getUsuarioId(), autor);
                }
            }
        }

        return ResultadoOperacion.ok(res.getMensaje(), feed != null ? feed : new ArrayList<>());
    }

    public ResultadoOperacion<Publicacion> obtenerPublicacion(int id) {
        JsonObject data = new JsonObject();
        data.addProperty("id", id);

        Response res = socketClient.enviar(Accion.OBTENER_PUBLICACION, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }

        Publicacion pub = socketClient.convertirRespuesta(res, Publicacion.class);
        return ResultadoOperacion.ok(res.getMensaje(), pub);
    }

    public ResultadoOperacion<Void> crearPublicacion(
            int usuarioId,
            int tipoPublicacionId,
            String urlContenido,
            String caption,
            String ubicacion) {
        JsonObject data = new JsonObject();
        data.addProperty("usuario_id", usuarioId);
        data.addProperty("tipo_publicacion_id", tipoPublicacionId);
        data.addProperty("url_contenido", urlContenido);
        data.addProperty("caption", caption);
        data.addProperty("ubicacion", ubicacion);

        Response res = socketClient.enviar(Accion.CREAR_PUBLICACION, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }
        return ResultadoOperacion.ok(res.getMensaje(), null);
    }

    public ResultadoOperacion<Void> eliminarPublicacion(int publicacionId, int usuarioId) {
        JsonObject data = new JsonObject();
        data.addProperty("publicacion_id", publicacionId);
        data.addProperty("usuario_id", usuarioId);

        Response res = socketClient.enviar(Accion.ELIMINAR_PUBLICACION, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }
        return ResultadoOperacion.ok(res.getMensaje(), null);
    }

    public ResultadoOperacion<Integer> darLikeYContar(int usuarioId, int publicacionId) {
        JsonObject dataLike = new JsonObject();
        dataLike.addProperty("usuario_id", usuarioId);
        dataLike.addProperty("publicacion_id", publicacionId);

        Response resLike = socketClient.enviar(Accion.DAR_LIKE, dataLike);
        if (!esOk(resLike)) {
            return ResultadoOperacion.error(resLike.getMensaje());
        }

        ResultadoOperacion<Integer> conteo = contarLikes(publicacionId);
        if (!conteo.isExito()) {
            return ResultadoOperacion.ok(resLike.getMensaje(), 0);
        }
        return ResultadoOperacion.ok(resLike.getMensaje(), conteo.getDatos());
    }

    public ResultadoOperacion<Integer> contarLikes(int publicacionId) {
        JsonObject data = new JsonObject();
        data.addProperty("publicacion_id", publicacionId);

        Response res = socketClient.enviar(Accion.CONTAR_LIKES, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }

        int total = 0;
        if (res.getResponse() instanceof Number) {
            total = ((Number) res.getResponse()).intValue();
        } else if (res.getResponse() != null) {
            try {
                total = Integer.parseInt(String.valueOf(res.getResponse()).replaceAll("\\.0$", ""));
            } catch (NumberFormatException ignored) {
                total = 0;
            }
        }
        return ResultadoOperacion.ok(res.getMensaje(), total);
    }

    public ResultadoOperacion<Comentario> comentarPublicacion(int usuarioId, int publicacionId, String texto) {
        JsonObject data = new JsonObject();
        data.addProperty("usuario_id", usuarioId);
        data.addProperty("publicacion_id", publicacionId);
        data.addProperty("texto", texto);

        Response res = socketClient.enviar(Accion.COMENTAR_PUBLICACION, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }

        Comentario nuevo = new Comentario(usuarioId, publicacionId, texto);
        nuevo.setFechaComentario(LocalDateTime.now());
        comentariosPorPublicacion
                .computeIfAbsent(publicacionId, k -> Collections.synchronizedList(new ArrayList<>()))
                .add(nuevo);

        return ResultadoOperacion.ok(res.getMensaje(), nuevo);
    }

    public ResultadoOperacion<List<Comentario>> obtenerComentarios(int publicacionId) {
        JsonObject data = new JsonObject();
        data.addProperty("publicacion_id", publicacionId);

        Response res = socketClient.enviar(Accion.OBTENER_COMENTARIOS, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }

        List<Comentario> lista = socketClient.convertirRespuesta(res, new TypeToken<List<Comentario>>() {
        });

        if (lista != null) {
            comentariosPorPublicacion.put(publicacionId, lista);
            // Guardamos los usuarios de los comentarios en caché
            for (Comentario c : lista) {
                if (c.getUsernameAutor() != null) {
                    Usuario autor = new Usuario();
                    autor.setId(c.getUsuarioId());
                    autor.setUsername(c.getUsernameAutor());
                    usuariosPorId.put(c.getUsuarioId(), autor);
                }
            }
        }

        return ResultadoOperacion.ok(res.getMensaje(), lista != null ? lista : new ArrayList<>());
    }

    public ResultadoOperacion<Mensaje> enviarMensaje(int emisorId, int receptorId, String contenido) {
        JsonObject data = new JsonObject();
        data.addProperty("emisor_id", emisorId);
        data.addProperty("receptor_id", receptorId);
        data.addProperty("contenido", contenido);

        Response res = socketClient.enviar(Accion.ENVIAR_MENSAJE, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }

        Mensaje msg = new Mensaje(emisorId, receptorId, contenido, "ENVIADO");
        msg.setFechaEnvio(LocalDateTime.now());
        historialMensajesLocal.add(msg);

        return ResultadoOperacion.ok(res.getMensaje(), msg);
    }

    public ResultadoOperacion<List<Mensaje>> obtenerMensajes(int emisor, int receptor) {
        JsonObject data = new JsonObject();
        data.addProperty("emisor_id", emisor);
        data.addProperty("receptor_id", receptor);

        Response res = socketClient.enviar(Accion.OBTENER_MENSAJES, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }

        List<Mensaje> lista = socketClient.convertirRespuesta(res, new TypeToken<List<Mensaje>>() {
        });

        if (lista != null && !lista.isEmpty()) {
            historialMensajesLocal.clear();
            historialMensajesLocal.addAll(lista);
        }

        return ResultadoOperacion.ok(res.getMensaje(), lista != null ? lista : new ArrayList<>());
    }

    public ResultadoOperacion<Map<String, Object>> verEstadisticasPost(int publicacionId, int usuarioId) {
        JsonObject data = new JsonObject();
        data.addProperty("publicacion_id", publicacionId);
        data.addProperty("usuario_id", usuarioId);

        Response res = socketClient.enviar(Accion.VER_ESTADISTICAS_POST, data);
        if (!esOk(res)) {
            return ResultadoOperacion.error(res.getMensaje());
        }

        Map<String, Object> stats = socketClient.convertirRespuesta(
                res,
                new TypeToken<Map<String, Object>>() {
                });
        return ResultadoOperacion.ok(res.getMensaje(), stats != null ? stats : new HashMap<>());
    }

    public <T> void ejecutarAsync(
            Callable<ResultadoOperacion<T>> tarea,
            Consumer<ResultadoOperacion<T>> onComplete) {
        new SwingWorker<ResultadoOperacion<T>, Void>() {
            @Override
            protected ResultadoOperacion<T> doInBackground() {
                try {
                    return tarea.call();
                } catch (Exception e) {
                    return ResultadoOperacion.error("Error inesperado: " + e.getMessage());
                }
            }

            @Override
            protected void done() {
                if (onComplete == null)
                    return;
                try {
                    onComplete.accept(get());
                } catch (Exception e) {
                    onComplete.accept(ResultadoOperacion.error("Error al procesar resultado: " + e.getMessage()));
                }
            }
        }.execute();
    }

    private boolean esOk(Response res) {
        return res != null && "OK".equalsIgnoreCase(res.getStatus());
    }
}