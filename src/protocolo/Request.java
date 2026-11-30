package protocolo;

import com.google.gson.JsonObject;

public class Request {
    private Accion request;
    private JsonObject data;

    public Request() {}

    public Request(Accion request, JsonObject data) {
        this.request = request;
        this.data = data;
    }

    public Accion getRequest() { return request; }
    public JsonObject getData() { return data; }
}