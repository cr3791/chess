package server.websocket;

import chess.ChessMove;
import chess.InvalidMoveException;
import com.google.gson.Gson;
import dataaccess.DataAccessException;
import dataaccess.sql.MySQLAuthDataAccess;
import dataaccess.sql.MySQLGameDataAccess;
import dataaccess.sql.MySQLUserDataAccess;
import io.javalin.websocket.*;
import model.GameData;
import org.jetbrains.annotations.NotNull;
import websocket.commands.MoveUserGameCommand;
import websocket.commands.UserGameCommand;
import org.eclipse.jetty.websocket.api.Session;
import websocket.messages.ErrorServerMessage;
import websocket.messages.LoadServerMessage;
import websocket.messages.NotificationServerMessage;

import java.io.IOException;

public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {
    MySQLUserDataAccess userDAO;
    MySQLGameDataAccess gameDAO;
    MySQLAuthDataAccess authDAO;
    WebSocketService wsService;
    private Gson g = new Gson();

    public WebSocketHandler(MySQLUserDataAccess userDAO, MySQLGameDataAccess gameDAO, MySQLAuthDataAccess authDAO){
        this.userDAO = userDAO;
        this.gameDAO = gameDAO;
        this.authDAO = authDAO;
        wsService = new WebSocketService(userDAO,gameDAO,authDAO);
    }

    private final ConnectionManager connections = new ConnectionManager();
    @Override
    public void handleClose(@NotNull WsCloseContext ctx) throws Exception {
        System.out.println("Websocket closed");
    }

    @Override
    public void handleConnect(@NotNull WsConnectContext ctx) throws Exception {
        System.out.println("Websocket connected");
        ctx.enableAutomaticPings();
    }

    @Override
    public void handleMessage(@NotNull WsMessageContext ctx) throws Exception {
        try{
            UserGameCommand command = g.fromJson(ctx.message(), UserGameCommand.class);
            switch (command.getCommandType()){
                case CONNECT:
                    connect(command.getGameID(),command.getAuthToken(), ctx.session);
                    break;
                case LEAVE:
                    leave(command.getGameID(),command.getAuthToken(), ctx.session);
                    break;
                case RESIGN:
                    resign(command.getGameID(),command.getAuthToken(), ctx.session);
                    break;
                case MAKE_MOVE:
                    MoveUserGameCommand moveCommand = g.fromJson(ctx.message(), MoveUserGameCommand.class);
                    makeMove(moveCommand.getGameID(),moveCommand.getAuthToken(), ctx.session, moveCommand.getMove());
                    break;
            }
        } catch (IOException ex){
            ex.printStackTrace();
        }
    }

    private void connect(int gameID, String authToken, Session session) throws IOException {
        try {
            connections.add(gameID, session);
            String message = wsService.connect(gameID, authToken);
            var notification = new NotificationServerMessage(message);

            connections.broadcast(gameID, session, notification);
            try {
                GameData game = wsService.loadGame(gameID);
                String gson = g.toJson(new LoadServerMessage(game));
                session.getRemote().sendString(gson);
            } catch (DataAccessException ex) {
                String gson = g.toJson(new ErrorServerMessage("Please input correct information"));
                session.getRemote().sendString(gson);
            }
        } catch (DataAccessException ex){
            String gson = g.toJson(new ErrorServerMessage("Please input correct information"));
            session.getRemote().sendString(gson);
        }
    }

    private void leave(int gameID, String authToken, Session session)throws IOException {
        try {
            String message = wsService.leave(gameID, authToken);
            var notification = new NotificationServerMessage(message);
            connections.remove(gameID, session);
            connections.broadcast(gameID, session, notification);
        } catch (DataAccessException ex){
            String gson = g.toJson(new ErrorServerMessage("Please input correct information"));
            session.getRemote().sendString(gson);
        } catch (IOException ex){
            String gson = g.toJson(new ErrorServerMessage("There was a problem with the Session. Please try again."));
            session.getRemote().sendString(gson);
        }
    }

    private void resign(int gameID, String authToken, Session session)throws IOException {
        try {
            String message = wsService.resign(gameID, authToken);
            var notification = new NotificationServerMessage(message);
            String gsonNoti = g.toJson(notification);
            session.getRemote().sendString(gsonNoti);
            connections.broadcast(gameID, session, notification);
            connections.remove(gameID, session);
        } catch (DataAccessException ex){
            String gson = g.toJson(new ErrorServerMessage("Please input correct information"));
            session.getRemote().sendString(gson);
        } catch (IOException ex){
            String gson = g.toJson(new ErrorServerMessage("There was a problem with the Session. Please try again."));
            session.getRemote().sendString(gson);
        } catch (InvalidMoveException e) {
            String message = "";
            if(e.getMessage().contains("resign")) {
                message = g.toJson(new ErrorServerMessage("Observers cannot resign."));
            } else {
                message = g.toJson(new ErrorServerMessage("The game is already over."));
            }
            session.getRemote().sendString(message);
        }
    }

    private void makeMove(int gameID, String authToken, Session session, ChessMove move) throws IOException {
        //add a boolean for checkmate check
        try{
            String message = wsService.makeMove(gameID, authToken, move);
            var notification = new NotificationServerMessage(message);
            connections.broadcast(gameID, session, notification);

            GameData game = wsService.loadGame(gameID);
            var loadServer = new LoadServerMessage(game);
            String gson = g.toJson(loadServer);
            session.getRemote().sendString(gson);
            connections.broadcast(gameID, session, loadServer);

            String checkMate = wsService.checkCheckmate(gameID);
            if(checkMate!=null){
                String checkMateMessage = String.format("%s is in checkmate!",checkMate);
                var checkMateNotification = new NotificationServerMessage(checkMateMessage);
                String checkMateGson = g.toJson(checkMateNotification);
                session.getRemote().sendString(checkMateGson);
                connections.broadcast(gameID, session, checkMateNotification);
            } else {
                String check = wsService.checkCheck(gameID);
                if(check!=null){
                    String checkMessage = String.format("%s is in check!",check);
                    var checkNotification = new NotificationServerMessage(checkMessage);
                    String checkGson = g.toJson(checkNotification);
                    session.getRemote().sendString(checkGson);
                    connections.broadcast(gameID, session, checkNotification);
                }
            }

        } catch (DataAccessException ex){
            String gson = g.toJson(new ErrorServerMessage("Please input correct information"));
            session.getRemote().sendString(gson);
        } catch (IOException ex){
            String gson = g.toJson(new ErrorServerMessage("There was a problem with the Session. Please try again."));
            session.getRemote().sendString(gson);
        } catch (InvalidMoveException ex) {
            String gson = g.toJson(new ErrorServerMessage(ex.getMessage()));
            session.getRemote().sendString(gson);
        } catch (CheckmateMoveException ex){
            String gson = g.toJson(new ErrorServerMessage("You are in checkmate and cannot move."));
            session.getRemote().sendString(gson);
        }
    }
}
