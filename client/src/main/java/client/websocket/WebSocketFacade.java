package client.websocket;

import com.google.gson.Gson;
import jdk.jshell.spi.ExecutionControl;
import websocket.messages.ServerMessage;

import jakarta.websocket.*;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class WebSocketFacade extends Endpoint{

    Session session;
    NotificationHandler notiHandler;

    public WebSocketFacade(String url) throws Exception {
        try{
            url = url.replace("https","ws");
            URI socketURI = new URI(url+"/ws");
            this.notiHandler = notiHandler;

            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            this.session = container.connectToServer(this, socketURI);


        } catch (DeploymentException | IOException | URISyntaxException ex){
            throw new Exception(ex.getMessage());
        }
    }

    public void addMessageHandler(NotificationHandler notificationHandler){
        this.session.addMessageHandler(new MessageHandler.Whole<String>(){
            @Override
            public void onMessage(String message){
                ServerMessage serverMessage = new Gson().fromJson(message, ServerMessage.class);
                notiHandler.notify(serverMessage);
            }
        });
    }

    public void loadGame() throws Exception{

    }

    @Override
    public void onOpen(Session session, EndpointConfig endpointConfig) {
    }
}
