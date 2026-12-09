package client.websocket;

import chess.ChessMove;
import com.google.gson.Gson;
import websocket.commands.MoveUserGameCommand;
import websocket.commands.UserGameCommand;

import jakarta.websocket.*;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class WebSocketFacade extends Endpoint{

    Session session;
    NotificationHandler notiHandler;
    Gson g = new Gson();

    public WebSocketFacade(String url) throws Exception {
        try{
            url = url.replace("http","ws");
            URI socketURI = new URI(url+"/ws");

            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            this.session = container.connectToServer(this, socketURI);

        } catch (DeploymentException | IOException | URISyntaxException ex){
            throw new Exception(ex.getMessage());
        }
    }

    public void addMessageHandler(NotificationHandler notificationHandler){
        this.notiHandler = notificationHandler;
        this.session.addMessageHandler(new MessageHandler.Whole<String>(){
            @Override
            public void onMessage(String message){
                notiHandler.notify(message);
            }
        });
    }

    public void connectGame(String authToken,int gameID) throws Exception{
        try{
            var command = new UserGameCommand(UserGameCommand.CommandType.CONNECT,authToken,gameID);
            this.session.getBasicRemote().sendText(g.toJson(command));
        } catch(IOException ex){
            throw new Exception(ex.getMessage());
        }
    }

    public void makeMove(String authToken, int gameID, ChessMove move) throws Exception {
        try{
            var command = new MoveUserGameCommand(MoveUserGameCommand.CommandType.MAKE_MOVE,authToken,gameID,move);
            this.session.getBasicRemote().sendText(g.toJson(command));
        } catch(IOException ex){
            throw new Exception(ex.getMessage());
        }
    }

    public void leaveGame(String authToken, int gameID) throws Exception{
        try{
            var command = new UserGameCommand(UserGameCommand.CommandType.LEAVE,authToken,gameID);
            this.session.getBasicRemote().sendText(g.toJson(command));
        } catch(IOException ex){
            throw new Exception(ex.getMessage());
        }
    }

    public void resignGame(String authToken, int gameID) throws Exception{
        try{
            var command = new UserGameCommand(UserGameCommand.CommandType.RESIGN,authToken,gameID);
            this.session.getBasicRemote().sendText(g.toJson(command));
        } catch(IOException ex){
            throw new Exception(ex.getMessage());
        }
    }

    @Override
    public void onOpen(Session session, EndpointConfig endpointConfig) {
    }
}
