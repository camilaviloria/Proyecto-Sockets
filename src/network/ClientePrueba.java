package network;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import protocolo.Accion;
import protocolo.Request;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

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

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}