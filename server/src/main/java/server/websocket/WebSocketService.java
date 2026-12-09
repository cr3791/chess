package server.websocket;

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
    public WebSocketService(UserDataAccess userDAO, GameDataAccess gameDAO, AuthDataAccess authDAO){
        this.userDAO = userDAO;
        this.gameDAO = gameDAO;
        this.authDAO = authDAO;
    }
    public String connect(int gameID, String authToken) throws DataAccessException {
        try {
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

            String color = "";
            GameData game = gameDAO.getGame(gameID);
            if (game==null){
                throw new DataAccessException("Use proper inputs");
            }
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
}
