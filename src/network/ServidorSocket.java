package network;

import db.DBComponent;
import db.PostgresDBComponent;
import service.RedSocialService;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServidorSocket {
    private static final int PUERTO = 5050;

    // NUEVO: Mapa para guardar a los usuarios conectados en tiempo real.
    // Clave (Integer): ID del usuario. Valor (PrintWriter): Su canal de escritura.
    public static final Map<Integer, PrintWriter> clientesOnline = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        // Cambia a PostgresDBComponent si prefieres PostgreSQL
        DBComponent db = new PostgresDBComponent(); 
        db.conectar();

        RedSocialService service = new RedSocialService(db);
        RequestHandler handler = new RequestHandler(service);

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            System.out.println("Servidor Socket escuchando en el puerto " + PUERTO + "...");

            while (true) {
                Socket cliente = serverSocket.accept();
                System.out.println("Cliente conectado desde: " + cliente.getInetAddress());
                new Thread(() -> atenderCliente(cliente, handler)).start();
            }
        } catch (Exception e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        } finally {
            db.desconectar();
        }
    }

    private static void atenderCliente(Socket cliente, RequestHandler handler) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
            PrintWriter out = new PrintWriter(cliente.getOutputStream(), true)
        ) {
            String lineaJson;
            while ((lineaJson = in.readLine()) != null) {
                System.out.println("Cliente -> " + lineaJson);
                
                // Le pasamos el 'out' del cliente al handler para que lo registre si es un LOGIN
                String respuestaJson = handler.procesarPeticion(lineaJson, out);
                
                out.println(respuestaJson);
                System.out.println("Servidor -> " + respuestaJson);
            }
        } catch (Exception e) {
            System.out.println("Cliente desconectado: " + e.getMessage());
        }
    }
}