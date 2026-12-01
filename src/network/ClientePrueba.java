package network;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import protocolo.Accion;
import protocolo.Request;

public class ClientePrueba {
    public static void main(String[] args) {
        Gson gson = new Gson();

        try (
            Socket socket = new Socket("localhost", 5050);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            JsonObject datosRegistro = new JsonObject();
            datosRegistro.addProperty("username", "camila_socket");
            datosRegistro.addProperty("email", "camila_socket@correo.com");
            datosRegistro.addProperty("password", "hash123");
            datosRegistro.addProperty("tipo_usuario_id", 1);

            Request reqRegistro = new Request(Accion.REGISTRAR_USUARIO, datosRegistro);
            out.println(gson.toJson(reqRegistro));
            System.out.println("Respuesta 1: " + in.readLine());

            JsonObject datosBusqueda = new JsonObject();
            datosBusqueda.addProperty("username", "camila_socket");

            Request reqBuscar = new Request(Accion.OBTENER_USUARIO, datosBusqueda);
            out.println(gson.toJson(reqBuscar));
            System.out.println("Respuesta 2: " + in.readLine());

            JsonObject datosLogin = new JsonObject();
            datosLogin.addProperty("username", "camila_socket");
            datosLogin.addProperty("password", "hash123");

            Request reqLogin = new Request(Accion.LOGIN, datosLogin);
            out.println(gson.toJson(reqLogin));
            System.out.println("Respuesta 3 (Login): " + in.readLine());

            JsonObject datosFeed = new JsonObject();
            datosFeed.addProperty("limite", 10);
            datosFeed.addProperty("offset", 0);

            Request reqFeed = new Request(Accion.OBTENER_FEED, datosFeed);
            out.println(gson.toJson(reqFeed));
            System.out.println("Respuesta 4 (Feed): " + in.readLine());

            JsonObject datosStats = new JsonObject();
            datosStats.addProperty("publicacion_id", 1);
            datosStats.addProperty("usuario_id", 4);

            Request reqStats = new Request(Accion.VER_ESTADISTICAS_POST, datosStats);
            out.println(gson.toJson(reqStats));
            System.out.println("Respuesta 5 (Estadisticas): " + in.readLine());

            JsonObject datosEliminar = new JsonObject();
            datosEliminar.addProperty("publicacion_id", 1);
            datosEliminar.addProperty("usuario_id", 4);

            Request reqEliminar = new Request(Accion.ELIMINAR_PUBLICACION, datosEliminar);
            out.println(gson.toJson(reqEliminar));
            System.out.println("Respuesta 6 (Eliminar publicacion): " + in.readLine());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}