package server.websocket;

import com.google.gson.Gson;
import org.eclipse.jetty.websocket.api.Session;
import websocket.messages.ServerMessage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {
    public final ConcurrentHashMap<Integer, ArrayList<Session>> connections = new ConcurrentHashMap<>();

    public void add(int gameID, Session sesh){
        if(!connections.containsKey(gameID)) {
            connections.put(gameID, new ArrayList<>());
        }
        connections.get(gameID).add(sesh);
    }

    public void remove(int gameID, Session sesh){
        if(connections.containsKey(gameID)) {
            connections.get(gameID).remove(sesh);
        }
    }

    public void broadcast(int gameID, Session excludeSession, ServerMessage serverMessage) throws IOException {
        String message = new Gson().toJson(serverMessage);
        for(Session sesh : connections.get(gameID)){
            if(sesh.isOpen()){
                if(!sesh.equals(excludeSession)){
                    sesh.getRemote().sendString(message);
                }
            }
        }
    }
}
