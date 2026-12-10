package ui;

import chess.ChessGame;
import chess.ChessMove;
import chess.ChessPiece;
import chess.ChessPosition;
import client.websocket.NotificationHandler;
import client.websocket.WebSocketFacade;
import com.google.gson.Gson;
import model.GameData;
import websocket.messages.ErrorServerMessage;
import websocket.messages.LoadServerMessage;
import websocket.messages.NotificationServerMessage;
import websocket.messages.ServerMessage;

import java.util.*;

public class GamePlayUI implements NotificationHandler {
    private final ServerFacade facade;
    private final WebSocketFacade ws;
    private State state;
    private Gson g = new Gson();
    public GamePlayUI(ServerFacade facade, WebSocketFacade ws, State state) {
        this.facade = facade;
        this.state = state;
        this.ws = ws;
    }

    public State eval(List<String> inputs, State currentState){
        this.state = currentState;
        switch (inputs.getFirst()) {
            case "help":
                state.setMessage(help());
                break;
            case "redraw":
                String board = state.drawGame();
                String message = String.format("\nHere is the board!\n\n%s\n\n",board);
                state.setMessage(message);
                break;
            case "leave":
                leave();
                state.setLogIn(state.getUsername());
                state.setMessage("\nYou have successfully left the game\n\n");
                break;
            case "move":
                move(inputs);
                break;
            case "resign":
                resign();
                break;
            case "highlight":
                highlight(inputs.get(1));
                String highlightBoard = state.drawGame();
                String highlightMessage = String.format("\nHere is the board!\n\n%s\n\n",highlightBoard);
                state.setMessage(highlightMessage);
                break;
            default:
                state.setMessage("That command is not recognized. Try typing 'help' to see valid commands\n\n");
        }
        return state;
    }

    public void notify(String gsonInformation){
        ServerMessage serverMessage = g.fromJson(gsonInformation,ServerMessage.class);
        switch(serverMessage.getServerMessageType()){
            case NOTIFICATION:
                NotificationServerMessage notiServerMessage = g.fromJson(gsonInformation,NotificationServerMessage.class);
                String message = String.format("%s\n\n%s\n\n{In Game} >>> ",state.drawGame(),notiServerMessage.getMessage());
                System.out.println(message);
                break;
            case LOAD_GAME:
                LoadServerMessage loadServerMessage = g.fromJson(gsonInformation, LoadServerMessage.class);
                GameData game = loadServerMessage.getGame();
                state.updateGame(game);
                System.out.printf("\n%s\n\n",state.drawGame());
                System.out.println("{In Game} >>> ");
                break;
            case ERROR:
                ErrorServerMessage errorServerMessage = g.fromJson(gsonInformation, ErrorServerMessage.class);
                String errorMessage = String.format("%s\n\n{In Game} >> ",errorServerMessage.getErrorMessage());
                System.out.println(errorMessage);
                break;
        }
    }

    private void leave(){
        try{
            GameData game = state.getGameData();
            ws.leaveGame(facade.getAuthToken(),game.gameID());
            state.setMessage("");
        } catch (Exception e){
            state.setMessage(e.getMessage());
        }
    }

    private void move(List<String> inputs){
        try{
            GameData gameData = state.getGameData();
            ChessGame game = gameData.game();
            validateInputs(4,inputs.get(1));
            String[] positions = inputs.get(1).split("(?<=\\G.{2})");

            ChessPosition startPosition = getPosition(positions[0]);
            ChessPosition endPosition = getPosition(positions[1]);

            ChessPiece piece = game.getBoard().getPiece(startPosition);

            ChessPiece.PieceType promotion = null;
            if(piece!=null && checkPromotion(endPosition,piece)){
                Scanner scanner = new Scanner(System.in);
                System.out.println("\n\nIt seems like the piece you are moving is a pawn to a promotion square.\nPlease select a promotion type:  ");
                while(promotion==null) {
                    String line = scanner.nextLine();
                    promotion = promote(line);

                    if (promotion == null) {
                        System.out.println("\n\nPlease enter the promotion type again (Queen, Bishop, Knight Rook).\n\tEnter type here:  ");
                    }
                }
            }

            ChessMove move = new ChessMove(startPosition, endPosition, promotion);
            String authToken = facade.getAuthToken();
            ws.makeMove(authToken,gameData.gameID(),move);
            ArrayList<GameData> games = facade.getGameList();
            for(GameData updateGame : games){
                if(updateGame.gameID()==gameData.gameID()){
                    state.updateGame(updateGame);
                }
            }
            state.setMessage("");
        } catch (Exception ex){
            state.setMessage(ex.getMessage());
        }
    }

    private ChessPiece.PieceType promote(String input){
        List<String> list = new ArrayList<>(Arrays.asList(input.toLowerCase().split(" ")));

        if(list.size()==1){
            list.getFirst().toLowerCase();
            switch(list.getFirst()){
                case ("queen"):
                    return ChessPiece.PieceType.QUEEN;
                case ("bishop"):
                    return ChessPiece.PieceType.BISHOP;
                case ("knight"):
                    return ChessPiece.PieceType.KNIGHT;
                case ("rook"):
                    return ChessPiece.PieceType.ROOK;
            }
        }

        return null;
    }

    private boolean checkPromotion(ChessPosition position, ChessPiece piece){
        if(piece.getPieceType()== ChessPiece.PieceType.PAWN){
            ChessGame.TeamColor color = piece.getTeamColor();

            if(color==ChessGame.TeamColor.WHITE && position.getRow()==1){
                return true;
            } else {
                return position.getRow() == 8;
            }
        }
        return false;
    }

    private void resign(){
        try{
            GameData game = state.getGameData();

            Scanner scanner = new Scanner(System.in);
            System.out.println("\n\nAre you sure you would like to resign?  ");
            String line = scanner.nextLine().toLowerCase();

            if(line.contains("yes")){
                ws.resignGame(facade.getAuthToken(),game.gameID());
                state.setMessage("You have resigned from the game.\n\n");
                state.setLogIn(state.getUsername());
            } else {
                state.setMessage("Good luck as you continue the game!\n\n");
            }
        } catch (Exception e){
            state.setMessage(e.getMessage());
        }
    }

    private void highlight(String positions){
        try{
            ChessGame game = state.getGameData().game();
            validateInputs(2,positions);

            ChessPosition position = getPosition(positions);

            Collection<ChessMove> moves = game.validMoves(position);
            for (ChessMove move : moves){
                state.highlightPiece(move.getEndPosition().getRow(),move.getEndPosition().getColumn());
                state.highlightPiece(move.getStartPosition().getRow(),move.getStartPosition().getColumn());
            }
        } catch (Exception ex){
            state.setMessage(ex.getMessage());
        }

    }

    private void validateInputs(int length, String positions) throws Exception {
        if (positions.length() != length) {
            throw new Exception("\nPlease check your inputs\n\n");
        } else if (length == 2 && !positions.matches("[a-hA-H][1-8]")) {
            throw new Exception("\nPlease enter a valid chess position\n\n");
        } else if (length == 4 && !positions.matches("[a-hA-H][1-8][a-hA-H][1-8]")) {
            throw new Exception("\nPlease enter a valid chess position\n\n");
        }
    }

    private ChessPosition getPosition(String position) {
        char[] index = position.toCharArray();
        int row = index[1]-'0';

        index[0] = Character.toUpperCase(index[0]);
        int col = index[0]-'@';

        return new ChessPosition(row,col);
    }

    private String help(){
        String moveInfo = "\tmove <START><END> - move chess piece to new location (ex: move e2e4)";
        String highlightInfo = "\thighlight <POSITION> - shows all legal moves for selected position";
        String redrawInfo = "\tredraw - redraws the board";
        String resignInfo = "\tresign - forfeit and leave game";
        String leaveInfo = "\tleave - leave current game";
        String helpInfo = "\thelp - see possible commands";
        return String.format("\n%s\n%s\n%s\n%s\n%s\n%s\n\n",moveInfo,highlightInfo,redrawInfo,resignInfo,leaveInfo,helpInfo);
    }
}
