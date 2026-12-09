package server.websocket;

public class CheckmateMoveException extends RuntimeException {
    public CheckmateMoveException(String message) {
        super(message);
    }
}
