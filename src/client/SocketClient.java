package client;

import com.google.gson.*;
import java.io.*;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.function.Consumer;
import protocolo.*;

public class SocketClient {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 5050;

    private final String host;
    private final int port;
    private final Gson gson;
    private final Object ioLock = new Object();
    private boolean operacionEnCurso = false; // CANDADO PARA EVITAR CONFLICTOS

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Consumer<String> onMensajeRecibido;

    public SocketClient() { this(DEFAULT_HOST, DEFAULT_PORT); }

    public SocketClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>) (src, t, c) -> src == null ? null : new JsonPrimitive(src.toString()))
                .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (json, t, c) -> {
                    if (json == null || json.isJsonNull()) return null;
                    try { return LocalDateTime.parse(json.getAsString()); } catch (Exception e) { return null; }
                }).create();
    }

    public void setOnMensajeRecibido(Consumer<String> callback) { this.onMensajeRecibido = callback; }

    public boolean conectar() {
        synchronized (ioLock) {
            try {
                if (estaConectado()) return true;
                this.socket = new Socket(host, port);
                this.out = new PrintWriter(socket.getOutputStream(), true);
                this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                return true;
            } catch (IOException e) { desconectarInterno(); return false; }
        }
    }

    public void iniciarEscuchaPush() {
        new Thread(() -> {
            try {
                String linea;
                while ((linea = in.readLine()) != null) {
                    // SOLO se activa si NO hay operación en curso y es un Push
                    if (!operacionEnCurso && linea.contains("NUEVO_MENSAJE_PUSH")) {
                        if (onMensajeRecibido != null) onMensajeRecibido.accept(linea);
                    }
                }
            } catch (Exception ignored) {}
        }).start();
    }

    public Response enviar(Accion accion, JsonObject data) {
        synchronized (ioLock) {
            if (!estaConectado() && !conectar()) return Response.error("No conectado.");
            try {
                operacionEnCurso = true; // Bloquea el escucha
                Request req = new Request(accion, data != null ? data : new JsonObject());
                out.println(gson.toJson(req));
                String jsonRes = in.readLine();
                if (jsonRes == null) { desconectarInterno(); return Response.error("Cerrado."); }
                return gson.fromJson(jsonRes, Response.class);
            } catch (Exception e) {
                desconectarInterno();
                return Response.error("Error: " + e.getMessage());
            } finally {
                operacionEnCurso = false; // Desbloquea el escucha
            }
        }
    }

    public void desconectar() { synchronized (ioLock) { desconectarInterno(); } }
    private void desconectarInterno() {
        try { if (in != null) in.close(); } catch (IOException ignored) {}
        if (out != null) out.close();
        try { if (socket != null && !socket.isClosed()) socket.close(); } catch (IOException ignored) {}
        in = null; out = null; socket = null;
    }
    public boolean estaConectado() { return socket != null && socket.isConnected() && !socket.isClosed() && out != null && in != null; }

    public <T> T convertirRespuesta(Response res, Class<T> targetClass) {
        if (res == null || res.getResponse() == null) return null;
        return gson.fromJson(gson.toJsonTree(res.getResponse()), targetClass);
    }
    public <T> T convertirRespuesta(Response res, java.lang.reflect.Type targetType) {
        if (res == null || res.getResponse() == null) return null;
        return gson.fromJson(gson.toJsonTree(res.getResponse()), targetType);
    }
    public <T> T convertirRespuesta(Response res, com.google.gson.reflect.TypeToken<T> typeToken) {
        return convertirRespuesta(res, typeToken.getType());
    }
    public Gson getGson() { return gson; }
}