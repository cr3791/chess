package server.websocket;

import chess.*;
import com.google.gson.Gson;
import dataaccess.AuthDataAccess;
import dataaccess.DataAccessException;
import dataaccess.GameDataAccess;
import dataaccess.UserDataAccess;

import model.AuthData;
import model.GameData;

import java.util.ArrayList;

public class WebSocketService {
    UserDataAccess userDAO;
    GameDataAccess gameDAO;
    AuthDataAccess authDAO;
    private Gson g = new Gson();
    public WebSocketService(UserDataAccess userDAO, GameDataAccess gameDAO, AuthDataAccess authDAO){
        this.userDAO = userDAO;
        this.gameDAO = gameDAO;
        this.authDAO = authDAO;
    }
    public String connect(int gameID, String authToken) throws DataAccessException {
        try {
            String username = getUsername(authToken);

            String color = "";
            GameData game = getGame(gameID);

            if(username.equals(game.whiteUsername())){
                color = "white";
            } else if (username.equals(game.blackUsername())){
                color = "black";
            }

            return String.format("%s has joined as %s", username, color);

        } catch (DataAccessException ex){
            throw new DataAccessException("Please input the proper information");
        }
    }

    public GameData loadGame(int gameID) throws DataAccessException{
        GameData game = gameDAO.getGame(gameID);
        if (game!=null){
            return game;
        }
        throw new DataAccessException("No game exists");
    }

    public String makeMove(int gameID, String authToken, ChessMove move) throws DataAccessException, InvalidMoveException, CheckmateMoveException {
        try{
            String username = getUsername(authToken);
            GameData gameData = getGame(gameID);
            ChessGame game = gameData.game();

            if(game.isInCheckmate(game.getTeamTurn()) || game.getGameEnd()){
                throw new CheckmateMoveException("You are in checkmate");
            }

            ChessPiece checkPiece = game.getBoard().getPiece(move.getStartPosition());
            if(checkPiece!=null && getColor(username,gameData)!=checkPiece.getTeamColor()){
                throw new InvalidMoveException("You cannot move the opposite team's pieces.");
            }

            game.makeMove(move);
            ChessPiece piece = game.getBoard().getPiece(move.getEndPosition());
            String startPosition = convertPosition(move.getStartPosition());
            String endPosition = convertPosition(move.getEndPosition());
            gameDAO.makeMove(gameID, g.toJson(game));

            return String.format("%s moved %s from %s to %s", username, piece.getPieceType(),startPosition,endPosition);
        } catch (DataAccessException ex){
            throw new DataAccessException("Bad Inputs");
        } catch (InvalidMoveException e) {
            if(e.getMessage().contains("opposite")){
                throw new InvalidMoveException(e.getMessage());
            }
            throw new InvalidMoveException("This move is illegal");
        }
    }

    public String leave(int gameID, String authToken) throws DataAccessException{
        try {
            String username = getUsername(authToken);
            GameData gameData = getGame(gameID);
            if(gameData.whiteUsername()!= null && gameData.whiteUsername().equals(username)){
                gameDAO.addWhitePlayer(null,gameID);
            } else if (gameData.whiteUsername()!= null && gameData.blackUsername().equals(username)){
                gameDAO.addBlackPlayer(null,gameID);
            }

            return String.format("%s has left the '%s' game",username,gameData.gameName());
        } catch (DataAccessException ex){
            throw new DataAccessException("Bad Inputs");
        }
    }

    public String resign(int gameID, String authToken) throws DataAccessException, InvalidMoveException {
        try {
            String username = getUsername(authToken);
            GameData gameData = getGame(gameID);
            if(getColor(username,gameData)!=null){
                ChessGame game = gameDAO.getGame(gameID).game();
                if(!game.getGameEnd()) {
                    game.setGameEnd(true);
                } else {
                    throw new InvalidMoveException("The game is already over");
                }
                gameDAO.makeMove(gameID,g.toJson(game));
            } else {
                throw new InvalidMoveException("Observers cannot resign");
            }

            return String.format("%s has resigned from the '%s' game",username,gameData.gameName());
        } catch (DataAccessException ex){
            throw new DataAccessException("Bad Inputs");
        } catch (InvalidMoveException ex) {
            throw new InvalidMoveException(ex.getMessage());
        }
    }

    public String checkCheckmate(int gameID) throws DataAccessException {
        try{
            GameData gameData = getGame(gameID);
            ChessGame game = gameData.game();

            if(game.isInCheckmate(ChessGame.TeamColor.BLACK)){
                return gameData.blackUsername();
            } else if (game.isInCheckmate(ChessGame.TeamColor.WHITE)){
                return gameData.whiteUsername();
            }
            return null;
        } catch (DataAccessException ex){
            throw new DataAccessException("Bad Inputs");
        }
    }

    public String checkCheck(int gameID) throws DataAccessException {
        try{
            GameData gameData = getGame(gameID);
            ChessGame game = gameData.game();

            if(game.isInCheck(ChessGame.TeamColor.BLACK)){
                return gameData.blackUsername();
            } else if (game.isInCheck(ChessGame.TeamColor.WHITE)){
                return gameData.whiteUsername();
            }
            return null;
        } catch (DataAccessException ex){
            throw new DataAccessException("Bad Inputs");
        }
    }

    private String getUsername(String authToken) throws DataAccessException{
        ArrayList<AuthData> authList = authDAO.getAuthDataList();
        String username = "";
        for(AuthData auth : authList){
            if(authToken.equals(auth.authToken())){
                username = auth.username();
            }
        }
        if(username.equals("")){
            throw new DataAccessException("wrong auth token");
        }
        return username;
    }

    private GameData getGame(int gameID) throws DataAccessException{
        GameData game = gameDAO.getGame(gameID);
        if (game==null){
            throw new DataAccessException("Use proper inputs");
        }
        return game;
    }

    private ChessGame.TeamColor getColor(String username, GameData game){
        if(game.whiteUsername()!= null && game.whiteUsername().equals(username)){
            return ChessGame.TeamColor.WHITE;
        } else if (game.blackUsername()!= null && game.blackUsername().equals(username)){
            return ChessGame.TeamColor.BLACK;
        }
        return null;
    }

    private String convertPosition(ChessPosition position){
        int col = position.getColumn();
        int row = position.getRow();

        char colChar = convertCol(col);
        return String.format("%c%d", colChar,row);
    }

    private char convertCol(int col){
        return (char)(col+64);
    }
}
