package client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import protocolo.Accion;
import protocolo.Request;
import protocolo.Response;

public class SocketClient {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 5050;

    private final String host;
    private final int port;
    private final Gson gson;
    private final Object ioLock = new Object();

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public SocketClient() {
        this(DEFAULT_HOST, DEFAULT_PORT);
    }

    public SocketClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(
                        LocalDateTime.class,
                        (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                                src == null ? null : new JsonPrimitive(src.toString())
                )
                .registerTypeAdapter(
                        LocalDateTime.class,
                        (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) -> {
                            if (json == null || json.isJsonNull()) {
                                return null;
                            }
                            try {
                                return LocalDateTime.parse(json.getAsString());
                            } catch (DateTimeParseException ex) {
                                return null;
                            }
                        }
                )
                .create();
    }

    public boolean conectar() {
        synchronized (ioLock) {
            try {
                if (estaConectado()) {
                    return true;
                }
                this.socket = new Socket(host, port);
                this.out = new PrintWriter(socket.getOutputStream(), true);
                this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                return true;
            } catch (IOException e) {
                desconectarInterno();
                return false;
            }
        }
    }

    public void desconectar() {
        synchronized (ioLock) {
            desconectarInterno();
        }
    }

    private void desconectarInterno() {
        try {
            if (in != null) in.close();
        } catch (IOException ignored) {
        }
        if (out != null) {
            out.close();
        }
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {
        }
        in = null;
        out = null;
        socket = null;
    }

    public boolean estaConectado() {
        return socket != null && socket.isConnected() && !socket.isClosed() && out != null && in != null;
    }

    public Response enviar(Accion accion, JsonObject data) {
        synchronized (ioLock) {
            if (!estaConectado() && !conectar()) {
                return Response.error("No se pudo conectar al servidor en " + host + ":" + port + ".");
            }

            try {
                JsonObject payload = (data != null) ? data : new JsonObject();
                Request req = new Request(accion, payload);
                String jsonReq = gson.toJson(req);

                out.println(jsonReq);
                if (out.checkError()) {
                    desconectarInterno();
                    return Response.error("Error de escritura hacia el servidor.");
                }

                String jsonRes = in.readLine();
                if (jsonRes == null) {
                    desconectarInterno();
                    return Response.error("El servidor cerro la conexion inesperadamente.");
                }

                Response res = gson.fromJson(jsonRes, Response.class);
                if (res == null) {
                    return Response.error("Respuesta vacia o invalida del servidor.");
                }
                return res;
            } catch (Exception e) {
                desconectarInterno();
                return Response.error("Error de comunicacion: " + e.getMessage());
            }
        }
    }

    public <T> T convertirRespuesta(Response res, Class<T> targetClass) {
        if (res == null || res.getResponse() == null) {
            return null;
        }
        JsonElement element = gson.toJsonTree(res.getResponse());
        return gson.fromJson(element, targetClass);
    }

    public <T> T convertirRespuesta(Response res, Type targetType) {
        if (res == null || res.getResponse() == null) {
            return null;
        }
        JsonElement element = gson.toJsonTree(res.getResponse());
        return gson.fromJson(element, targetType);
    }

    public <T> T convertirRespuesta(Response res, TypeToken<T> typeToken) {
        return convertirRespuesta(res, typeToken.getType());
    }

    public Gson getGson() {
        return gson;
    }
}