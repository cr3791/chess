package server.websocket;

import org.eclipse.jetty.websocket.api.Session;
import websocket.messages.ServerMessage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {
    public final ConcurrentHashMap<Integer, ArrayList<Session>> connections = new ConcurrentHashMap<>();

    public void add(int gameID, Session sesh){
        connections.put(gameID,)
    }

    public void broadcast(Session excludeSession, ServerMessage serverMessage) throws IOException {
        String message = serverMessage.toString();
        for (ArrayList<Session> sessions : connections.values()){
            for(Session sesh : sessions){
                if(sesh.isOpen()){
                    if(!sesh.equals(excludeSession)){
                        sesh.getRemote().sendString(message);
                    }
                }
            }

        }
    }
}
