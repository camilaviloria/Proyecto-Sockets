package service;

import db.DBComponent;
import modelo.Comentario;
import modelo.Contador;
import modelo.Mensaje;
import modelo.Publicacion;
import modelo.Usuario;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RedSocialService {
    private DBComponent db;

    public RedSocialService(DBComponent db) {
        this.db = db;
    }

    public void registrarUsuario(String username, String email, String password, int tipoUsuarioId) {
        System.out.println("\n--- INICIANDO TRANSACCION: REGISTRO DE USUARIO ---");
        db.beginTransaction();

        try {
            Map<String, Object> paramsBusqueda = new LinkedHashMap<>();
            paramsBusqueda.put("username", username);

            Contador resultado = db.buscarUno("contar_usuario_por_username", paramsBusqueda, Contador.class);

            System.out.println("DEBUG: Resultado de la BD: " + (resultado != null ? resultado.getTotal() : "null"));

            if (resultado != null && resultado.getTotal() > 0) {
                throw new Exception("El username '" + username + "' ya esta en uso.");
            }

            Map<String, Object> paramsInsert = new LinkedHashMap<>();
            paramsInsert.put("tipo_usuario_id", tipoUsuarioId);
            paramsInsert.put("username", username);
            paramsInsert.put("email", email);
            paramsInsert.put("password_hash", password);

            boolean exito = db.insertar("insertar_usuario", paramsInsert);

            if (!exito) {
                throw new Exception("Error al insertar en la base de datos.");
            }

            db.commit();
            System.out.println("Transaccion EXITOSA: Usuario '" + username + "' registrado.");

        } catch (Exception e) {
            db.rollback();
            System.err.println("Transaccion FALLIDA (ROLLBACK): " + e.getMessage());
        }
    }

    public Usuario login(String username, String password) {
        System.out.println("\n--- INICIANDO CONSULTA: LOGIN DE USUARIO ---");
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("username", username);
        params.put("password_hash", password);
        return db.buscarUno("login_usuario", params, Usuario.class);
    }

    public Usuario obtenerUsuario(String username) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("username", username);
        return db.buscarUno("obtener_usuario_por_username", params, Usuario.class);
    }

    public void crearPublicacion(int usuarioId, int tipoPublicacionId, String url, String caption, String ubicacion) {
        System.out.println("\n--- INICIANDO TRANSACCION: CREAR PUBLICACION ---");
        db.beginTransaction();

        try {
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("usuario_id", usuarioId);
            params.put("tipo_publicacion_id", tipoPublicacionId);
            params.put("url_contenido", url);
            params.put("caption", caption);
            params.put("ubicacion", ubicacion);

            boolean exito = db.insertar("insertar_publicacion", params);

            if (!exito) {
                throw new Exception("No se pudo guardar la publicacion.");
            }

            db.commit();
            System.out.println("Transaccion EXITOSA: Publicacion creada.");

        } catch (Exception e) {
            db.rollback();
            System.err.println("Transaccion FALLIDA (ROLLBACK): " + e.getMessage());
        }
    }

    public Publicacion obtenerPublicacion(int publicacionId) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("id", publicacionId);
        return db.buscarUno("obtener_publicacion_por_id", params, Publicacion.class);
    }

    public List<Publicacion> obtenerFeed(int limite, int offset) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("limite", limite);
        params.put("offset", offset);
        return db.buscarTodos("obtener_feed", params, Publicacion.class);
    }

    public void eliminarPublicacion(int publicacionId, int usuarioId) {
        System.out.println("\n--- INICIANDO TRANSACCION: ELIMINAR PUBLICACION ---");
        db.beginTransaction();

        try {
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("id", publicacionId);
            params.put("usuario_id", usuarioId);

            boolean exito = db.eliminar("eliminar_publicacion", params);

            if (!exito) {
                throw new Exception("No se pudo eliminar la publicacion.");
            }

            db.commit();
            System.out.println("Transaccion EXITOSA: Publicacion eliminada.");

        } catch (Exception e) {
            db.rollback();
            System.err.println("Error al eliminar publicacion (ROLLBACK): " + e.getMessage());
        }
    }

    // NUEVO MÉTODO
    public List<Mensaje> obtenerMensajes(int emisorId, int receptorId) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("emisor1", emisorId);
        params.put("receptor1", receptorId);
        params.put("emisor2", receptorId);
        params.put("receptor2", emisorId);
        return db.buscarTodos("obtener_mensajes", params, Mensaje.class);
    }

    public void darLike(int usuarioId, int publicacionId) {
        System.out.println("\n--- INICIANDO TRANSACCION: DAR LIKE ---");
        db.beginTransaction();

        try {
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("usuario_id", usuarioId);
            params.put("publicacion_id", publicacionId);

            boolean exito = db.insertar("insertar_like", params);

            if (!exito) {
                throw new Exception("No se pudo registrar el like.");
            }

            db.commit();
            System.out.println("Like registrado con exito.");

        } catch (Exception e) {
            db.rollback();
            System.err.println("Error al dar like (ROLLBACK): " + e.getMessage());
        }
    }

    public int contarLikes(int publicacionId) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("publicacion_id", publicacionId);
        Contador resultado = db.buscarUno("contar_likes_publicacion", params, Contador.class);
        return (resultado != null) ? resultado.getTotal() : 0;
    }

    public void actualizarBiografia(String username, String biografia) {
        db.beginTransaction();
        try {
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("biografia", biografia); // El primer ? es la biografía
            params.put("username", username); // El segundo ? es el username
            if (!db.insertar("actualizar_biografia", params))
                throw new Exception("Error al actualizar.");
            db.commit();
        } catch (Exception e) {
            db.rollback();
            System.err.println("Error al actualizar biografia: " + e.getMessage());
        }
    }

    public void comentarPublicacion(int usuarioId, int publicacionId, String texto) {
        System.out.println("\n--- INICIANDO TRANSACCION: COMENTAR PUBLICACION ---");
        db.beginTransaction();

        try {
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("usuario_id", usuarioId);
            params.put("publicacion_id", publicacionId);
            params.put("texto", texto);

            boolean exito = db.insertar("insertar_comentario", params);

            if (!exito) {
                throw new Exception("No se pudo guardar el comentario.");
            }

            db.commit();
            System.out.println("Comentario agregado con exito.");

        } catch (Exception e) {
            db.rollback();
            System.err.println("Error al comentar (ROLLBACK): " + e.getMessage());
        }
    }

    public List<Comentario> obtenerComentarios(int publicacionId) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("publicacion_id", publicacionId);
        return db.buscarTodos("obtener_comentarios_por_publicacion", params, Comentario.class);
    }

    public void enviarMensaje(int emisorId, int receptorId, String contenido) {
        System.out.println("\n--- INICIANDO TRANSACCION: ENVIAR MENSAJE ---");
        db.beginTransaction();

        try {
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("emisor_id", emisorId);
            params.put("receptor_id", receptorId);
            params.put("contenido", contenido);

            boolean exito = db.insertar("insertar_mensaje", params);

            if (!exito) {
                throw new Exception("No se pudo enviar el mensaje.");
            }

            db.commit();
            System.out.println("Mensaje enviado con exito.");

        } catch (Exception e) {
            db.rollback();
            System.err.println("Error al enviar mensaje (ROLLBACK): " + e.getMessage());
        }
    }

    public Map<String, Object> obtenerEstadisticasPost(int publicacionId, int usuarioId) {
        System.out.println("\n--- INICIANDO CONSULTA: ESTADISTICAS DE PUBLICACION ---");

        Map<String, Object> paramsUsuario = new LinkedHashMap<>();
        paramsUsuario.put("id", usuarioId);

        // Usamos la clase ResultadoTipoUsuario (sin advertencias)
        modelo.ResultadoTipoUsuario res = db.buscarUno("obtener_usuario_por_id", paramsUsuario,
                modelo.ResultadoTipoUsuario.class);

        int tipoUsuarioId = (res != null) ? res.getTipo_usuario_id() : 0;

        if (tipoUsuarioId != 2) {
            System.err.println("Acceso denegado: el usuario no tiene rol de Creador/Empresa.");
            return null;
        }

        int likes = contarLikes(publicacionId);

        Map<String, Object> paramsPub = new LinkedHashMap<>();
        paramsPub.put("publicacion_id", publicacionId);
        Contador totalComentarios = db.buscarUno("contar_comentarios_publicacion", paramsPub, Contador.class);

        Map<String, Object> stats = new HashMap<>();
        stats.put("publicacion_id", publicacionId);
        stats.put("total_likes", likes);
        stats.put("total_comentarios", totalComentarios != null ? totalComentarios.getTotal() : 0);
        return stats;
    }
}