package protocolo;

public class Response {
    private String status;
    private String mensaje;  
    private Object response; 

    public Response(String status, String mensaje, Object response) {
        this.status = status;
        this.mensaje = mensaje;
        this.response = response;
    }

    public static Response ok(Object datos) {
        return new Response("OK", "Operacion exitosa", datos);
    }

    public static Response ok(String mensaje, Object datos) {
        return new Response("OK", mensaje, datos);
    }

    public static Response error(String mensajeError) {
        return new Response("ERROR", mensajeError, null);
    }

    public String getStatus() {
        return status;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Object getResponse() {
        return response;
    }
}