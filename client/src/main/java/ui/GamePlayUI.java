package ui;

import chess.ChessGame;
import chess.ChessMove;
import chess.ChessPiece;
import chess.ChessPosition;
import client.websocket.NotificationHandler;
import client.websocket.WebSocketFacade;
import model.GameData;
import websocket.messages.ServerMessage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class GamePlayUI implements NotificationHandler {
    private final ServerFacade facade;
    private final WebSocketFacade ws;
    private State state;
    public GamePlayUI(ServerFacade facade, WebSocketFacade ws) {
        this.facade = facade;
        state = new State();
        this.ws = ws;
    }

    public State eval(List<String> inputs, State currentState){
        this.state = currentState;
        switch (inputs.getFirst()) {
            case "help":
                state.setMessage(help());
                break;
            case "redraw":
                state.setMessage("\nHere is the board!\n\n");
                break;
            case "leave":
                leave();
                state.setLogIn(state.getUsername());
                state.setMessage("\nYou have successfully left the game\n\n");
                break;
            case "move":
                state.setMessage("move");
                break;
            case "resign":
                state.setMessage("resign");
                break;
            case "highlight":
                highlight(inputs.get(1));
                break;
            default:
                state.setMessage("That command is not recognized. Try typing 'help' to see valid commands\n\n");
        }
        return state;
    }

    public void notify(ServerMessage serverMessage){

    }

    private void leave(){

    }

    private void move(String[] inputs){
        try{
            ChessGame game = state.getGameData().game();
            validateInputs(4,inputs[1]);
            String[] positions = inputs[1].split("(?<=\\G.{2})");

            ChessPosition startPosition = getPosition(positions[0]);
            ChessPosition endPosition = getPosition(positions[1]);

            ChessPiece piece = game.getBoard().getPiece(startPosition);

            if(piece!=null && facade.checkPromotion(endPosition,piece)){

            }

            ChessMove move = new ChessMove(startPosition, endPosition, null);

        } catch (Exception ex){
            state.setMessage(ex.getMessage());
        }
    }

    private void resign(){}

    private void highlight(String positions){
        try{
            ChessGame game = state.getGameData().game();
            validateInputs(2,positions);

            ChessPosition position = getPosition(positions);

            Collection<ChessMove> moves = game.validMoves(position);
            for (ChessMove move : moves){
                state.highlightPiece(move.getEndPosition().getRow(),move.getEndPosition().getColumn());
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
