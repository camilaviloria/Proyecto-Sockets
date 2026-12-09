package network;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import modelo.Mensaje;
import modelo.Publicacion;
import modelo.Usuario;
import protocolo.Request;
import protocolo.Response;
import service.RedSocialService;

public class RequestHandler {
    private final RedSocialService service;
    private final Gson gson;

    public RequestHandler(RedSocialService service) {
        this.service = service;
        this.gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class,
                (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                    new JsonPrimitive(src.toString()))
            .create();
    }

    public String procesarPeticion(String jsonInput, PrintWriter outCliente) {
        try {
            Request req = gson.fromJson(jsonInput, Request.class);
            if (req == null || req.getRequest() == null) return gson.toJson(Response.error("Peticion invalida."));

            JsonObject data = req.getData();

            switch (req.getRequest()) {
                case REGISTRAR_USUARIO: {
                    service.registrarUsuario(data.get("username").getAsString(), data.get("email").getAsString(), data.get("password").getAsString(), data.get("tipo_usuario_id").getAsInt());
                    return gson.toJson(Response.ok("Registro procesado", null));
                }

                case LOGIN: {
                    Usuario usuario = service.login(data.get("username").getAsString(), data.get("password").getAsString());
                    if (usuario == null) return gson.toJson(Response.error("Credenciales incorrectas."));
                    ServidorSocket.clientesOnline.put(usuario.getId(), outCliente); // Guardar para Push
                    return gson.toJson(Response.ok("Login exitoso", usuario));
                }

                case OBTENER_USUARIO: {
                    Usuario u = service.obtenerUsuario(data.get("username").getAsString());
                    if (u == null) return gson.toJson(Response.error("Usuario no encontrado."));
                    return gson.toJson(Response.ok(u));
                }

                case ACTUALIZAR_BIOGRAFIA: {
                    service.actualizarBiografia(data.get("username").getAsString(), data.get("biografia").getAsString());
                    return gson.toJson(Response.ok("Biografia actualizada.", null));
                }

                case CREAR_PUBLICACION: {
                    int usuarioId = data.get("usuario_id").getAsInt();
                    int tipoPublicacionId = data.get("tipo_publicacion_id").getAsInt();
                    String url = data.get("url_contenido").getAsString();
                    String caption = data.get("caption").getAsString();
                    String ubicacion = data.get("ubicacion").getAsString();

                    service.crearPublicacion(usuarioId, tipoPublicacionId, url, caption, ubicacion);
                    return gson.toJson(Response.ok("Publicacion creada.", null));
                }

                case OBTENER_PUBLICACION: {
                    int id = data.get("id").getAsInt();
                    Publicacion pub = service.obtenerPublicacion(id);
                    if (pub == null) return gson.toJson(Response.error("Publicacion no encontrada."));
                    return gson.toJson(Response.ok(pub));
                }

                case OBTENER_FEED: {
                    int limite = data.has("limite") ? data.get("limite").getAsInt() : 10;
                    int offset = data.has("offset") ? data.get("offset").getAsInt() : 0;
                    return gson.toJson(Response.ok(service.obtenerFeed(limite, offset)));
                }

                case ELIMINAR_PUBLICACION: {
                    int publicacionId = data.get("publicacion_id").getAsInt();
                    int usuarioId = data.get("usuario_id").getAsInt();
                    service.eliminarPublicacion(publicacionId, usuarioId);
                    return gson.toJson(Response.ok("Publicacion eliminada.", null));
                }

                case DAR_LIKE: {
                    int usuarioId = data.get("usuario_id").getAsInt();
                    int publicacionId = data.get("publicacion_id").getAsInt();
                    service.darLike(usuarioId, publicacionId);
                    return gson.toJson(Response.ok("Like procesado.", null));
                }

                case CONTAR_LIKES: {
                    int publicacionId = data.get("publicacion_id").getAsInt();
                    int total = service.contarLikes(publicacionId);
                    return gson.toJson(Response.ok(total));
                }

                case COMENTAR_PUBLICACION: {
                    int usuarioId = data.get("usuario_id").getAsInt();
                    int publicacionId = data.get("publicacion_id").getAsInt();
                    String texto = data.get("texto").getAsString();
                    service.comentarPublicacion(usuarioId, publicacionId, texto);
                    return gson.toJson(Response.ok("Comentario procesado.", null));
                }
                case OBTENER_COMENTARIOS: {
                    int pubId = data.get("publicacion_id").getAsInt();
                    return gson.toJson(Response.ok(service.obtenerComentarios(pubId)));
                }

                case ENVIAR_MENSAJE: {
                    int emisor = data.get("emisor_id").getAsInt();
                    int receptor = data.get("receptor_id").getAsInt();
                    String contenido = data.get("contenido").getAsString();
                    
                    service.enviarMensaje(emisor, receptor, contenido);
                    
                    PrintWriter outReceptor = ServidorSocket.clientesOnline.get(receptor);
                    if (outReceptor != null) {
                        Mensaje msj = new Mensaje(emisor, receptor, contenido, "RECIBIDO");
                        outReceptor.println(gson.toJson(Response.ok("NUEVO_MENSAJE_PUSH", msj)));
                    }
                    return gson.toJson(Response.ok("Mensaje enviado.", null));
                }
                case OBTENER_MENSAJES: {
                    int emisorM = data.get("emisor_id").getAsInt();
                    int receptorM = data.get("receptor_id").getAsInt();
                    return gson.toJson(Response.ok(service.obtenerMensajes(emisorM, receptorM)));
                }

                case VER_ESTADISTICAS_POST: {
                    int publicacionId = data.get("publicacion_id").getAsInt();
                    int usuarioId = data.get("usuario_id").getAsInt();
                    Map<String, Object> stats = service.obtenerEstadisticasPost(publicacionId, usuarioId);
                    if (stats == null) return gson.toJson(Response.error("Acceso denegado."));
                    return gson.toJson(Response.ok(stats));
                }

                default:
                    return gson.toJson(Response.error("Accion no implementada."));
            }
        } catch (Exception e) {
            return gson.toJson(Response.error("Error procesando JSON: " + e.getMessage()));
        }
    }
}