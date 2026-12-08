package ui;

import chess.ChessMove;
import client.websocket.NotificationHandler;
import client.websocket.WebSocketFacade;
import websocket.messages.ServerMessage;

import java.util.List;

public class GamePlayUI implements NotificationHandler {
    private final ServerFacade facade;
    private final WebSocketFacade ws;
    private State state;
    public GamePlayUI(ServerFacade facade) {
        this.facade = facade;
        state = new State();
        try {
            this.ws = new WebSocketFacade("https://localhost:8080", this);
        } catch (Exception ex) {
            state.setMessage(ex.getMessage());
            throw new RuntimeException(ex.getMessage());
        }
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
                state.setMessage("highlight");
                break;
            default:
                state.setMessage("That command is not recognized. Try typing 'help' to see valid commands\n\n");
        }
        return state;
    }

    public void notify(ServerMessage serverMessage){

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

    /*

    private void ChessMove(String input){

    }

     */
}
