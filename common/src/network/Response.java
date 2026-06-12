package network;

import java.io.Serializable;

public class Response implements Serializable {

    private String message;
    private Object argument;
    private ResponseStatus status;

    public Response(ResponseStatus status, String message){
        this.message = message;
        this.status = status;
    }

    public Response(ResponseStatus status, String message, Object argument) {
        this.message = message;
        this.argument = argument;
        this.status = status;
    }

    public String getMessage() {return message;}
    public Object getArgument() {return argument;}
    public ResponseStatus getStatus() {return status;}
}
