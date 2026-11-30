package network;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import java.time.LocalDateTime;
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

    public String procesarPeticion(String jsonInput) {
        try {
            Request req = gson.fromJson(jsonInput, Request.class);

            if (req == null || req.getRequest() == null) {
                return gson.toJson(Response.error("Peticion invalida o accion no reconocida."));
            }

            JsonObject data = req.getData();

            switch (req.getRequest()) {
                case REGISTRAR_USUARIO: {
                    String username = data.get("username").getAsString();
                    String email = data.get("email").getAsString();
                    String password = data.get("password").getAsString();
                    int tipoUsuarioId = data.get("tipo_usuario_id").getAsInt();

                    service.registrarUsuario(username, email, password, tipoUsuarioId);
                    return gson.toJson(Response.ok("Registro procesado para " + username, null));
                }

                case OBTENER_USUARIO: {
                    String username = data.get("username").getAsString();
                    Usuario usuario = service.obtenerUsuario(username);
                    if (usuario == null) {
                        return gson.toJson(Response.error("Usuario no encontrado: " + username));
                    }
                    return gson.toJson(Response.ok(usuario));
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
                    if (pub == null) {
                        return gson.toJson(Response.error("Publicacion no encontrada con ID: " + id));
                    }
                    return gson.toJson(Response.ok(pub));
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

                case ENVIAR_MENSAJE: {
                    int emisorId = data.get("emisor_id").getAsInt();
                    int receptorId = data.get("receptor_id").getAsInt();
                    String contenido = data.get("contenido").getAsString();

                    service.enviarMensaje(emisorId, receptorId, contenido);
                    return gson.toJson(Response.ok("Mensaje enviado.", null));
                }

                default:
                    return gson.toJson(Response.error("Accion no implementada."));
            }

        } catch (Exception e) {
            return gson.toJson(Response.error("Error procesando JSON: " + e.getMessage()));
        }
    }
}