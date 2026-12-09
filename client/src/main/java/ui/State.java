package ui;

import chess.ChessBoard;
import chess.ChessGame;
import chess.ChessPiece;
import chess.ChessPosition;
import model.GameData;

public class State {
    private String state;
    private boolean quit;
    private String username;
    private String message;
    private GameData currentGame;
    private boolean loggedIn;
    private final String[][] displayGame = new String[10][10];

    public State(){
        state = "Logged Out";
        quit = false;
        message = "";
        username = null;
        currentGame = null;
        loggedIn = false;
    }

    public String getState(){
        return state;
    }

    public void setLogIn(String username){
        this.username = username;
        loggedIn = true;
        state = "Logged In";
        currentGame = null;
    }

    public void setLogOut(){
        loggedIn = false;
        username = null;
        state = "Logged Out";
        currentGame = null;
    }

    public void updateGame(GameData game){
        currentGame = game;
    }

    public void setGamePlay(){
        state = "In Game";
    }

    public void quit(){
        quit = true;
    }

    public boolean isQuit(){
        return quit;
    }

    public void setMessage(String message){
        this.message = message;
    }

    public String getMessage(){
        return message;
    }

    public String getUsername(){
        return username;
    }

    public void setGame(GameData game){
        this.currentGame = game;
    }

    public GameData getGameData(){
        return currentGame;
    }

    public void makeBoard(){
        ChessBoard board = currentGame.game().getBoard();

        for(int row = 0; row < 10; row++){
            for(int col = 0; col < 10; col++){
                if(row == 0 | row == 9 | col == 0 | col == 9){
                    displayGame[row][col] = addBorder(row,col);
                } else if(board.getPiece(new ChessPosition(row,col))!= null){
                    displayGame[row][col] = addPiece(row,col,board);
                } else {
                    displayGame[row][col] = addBackground(row,col);
                }
            }
        }
    }

    public String drawGame(){
        String color = checkTeam();
        if(color.equals("BLACK")){
            return buildBoard(flipBoard(displayGame));
        }
        return buildBoard(displayGame);
    }

    private String[][] flipBoard(String[][] displayGame){

        String[][] boardPieces = displayGame.clone();

        for(int row = 0; row < 5; row++){
            for(int col = 0; col < 10; col++){
                String save = boardPieces[row][col];
                boardPieces[row][col] = boardPieces[9-row][9-col];
                boardPieces[9-row][9-col] = save;
            }
        }
        return boardPieces;
    }

    public void highlightPiece(int row, int col){
        String square = displayGame[row][col];
        String[] splitString = square.split("(?<=m)");
        String text = splitString[splitString.length-1];
        String updatedString;

        String textColor;
        String background;
        if((row+col)%2==0){
            textColor = String.format("%s", EscapeSequences.SET_TEXT_COLOR_BLACK);
            background = String.format("%s", EscapeSequences.SET_BG_COLOR_DARK_GREEN);
        } else {
            textColor = String.format("%s", EscapeSequences.SET_TEXT_COLOR_WHITE);
            background = String.format("%s", EscapeSequences.SET_BG_COLOR_GREEN);
        }
        updatedString = String.format("%s%s%s",background,textColor,text);

        displayGame[row][col] = updatedString;
    }

    private String buildBoard(String[][] boardPieces){
        StringBuilder build = new StringBuilder();
        for(int i = 9; i >=0; i--){
            for(int j = 0; j<10; j++){
                build.append(boardPieces[i][j]);
                if(j == 9){
                    build.append(String.format("%s\n",EscapeSequences.RESET_BG_COLOR));
                }
            }
        }
        return build + "\n" + EscapeSequences.RESET_TEXT_COLOR + EscapeSequences.RESET_TEXT_BOLD_FAINT;
    }

    private String addBorder(int row, int col){
        String square;
        if (row == 0 | row == 9){
            square = switch (col) {
                case 1 -> " a ";
                case 2 -> " b ";
                case 3 -> " c ";
                case 4 -> " d ";
                case 5 -> " e ";
                case 6 -> " f ";
                case 7 -> " g ";
                case 8 -> " h ";
                default -> String.format(EscapeSequences.EMPTY);
            };
        } else {
            square = switch (row) {
                case 1 -> " 1 ";
                case 2 -> " 2 ";
                case 3 -> " 3 ";
                case 4 -> " 4 ";
                case 5 -> " 5 ";
                case 6 -> " 6 ";
                case 7 -> " 7 ";
                case 8 -> " 8 ";
                default -> String.format(EscapeSequences.EMPTY);
            };
        }
        return String.format("%s%s%s",EscapeSequences.SET_BG_MAROON,EscapeSequences.SET_TEXT_COLOR_BLACK,square);
    }

    private String addPiece(int row, int col, ChessBoard board){
        ChessPiece piece = board.getPiece(new ChessPosition(row,col));
        String square = switch (piece.getTeamColor()) {
            case BLACK -> {
                square = getBlackPiece(piece.getPieceType());
                yield String.format("%s%s", EscapeSequences.SET_TEXT_COLOR_BLACK, square);
            }
            case WHITE -> {
                square = getWhitePiece(piece.getPieceType());
                yield String.format("%s%s", EscapeSequences.SET_TEXT_COLOR_WHITE, square);
            }
        };

        if((row+col)%2==0){
            square = String.format("%s%s",EscapeSequences.SET_BG_COLOR_DARK_GREY,square);
        } else {
            square = String.format("%s%s",EscapeSequences.SET_BG_COLOR_LIGHT_GREY,square);
        }
        return square;
    }

    private String addBackground(int row, int col){
        String square = EscapeSequences.EMPTY;
        if((row+col)%2==0){
            square = String.format("%s%s",EscapeSequences.SET_BG_COLOR_DARK_GREY,square);
        } else {
            square = String.format("%s%s",EscapeSequences.SET_BG_COLOR_LIGHT_GREY,square);
        }
        return square;
    }

    private String getBlackPiece(ChessPiece.PieceType type){
        return switch (type) {
            case KING -> EscapeSequences.BLACK_KING;
            case QUEEN -> EscapeSequences.BLACK_QUEEN;
            case BISHOP -> EscapeSequences.BLACK_BISHOP;
            case KNIGHT -> EscapeSequences.BLACK_KNIGHT;
            case ROOK -> EscapeSequences.BLACK_ROOK;
            case PAWN -> EscapeSequences.BLACK_PAWN;
        };
    }

    private String getWhitePiece(ChessPiece.PieceType type){
        return switch (type) {
            case KING -> EscapeSequences.WHITE_KING;
            case QUEEN -> EscapeSequences.WHITE_QUEEN;
            case BISHOP -> EscapeSequences.WHITE_BISHOP;
            case KNIGHT -> EscapeSequences.WHITE_KNIGHT;
            case ROOK -> EscapeSequences.WHITE_ROOK;
            case PAWN -> EscapeSequences.WHITE_PAWN;
        };
    }

    private String checkTeam(){
        if(username.equals(currentGame.blackUsername())) {
            return "BLACK";
        } else if (username.equals(currentGame.whiteUsername())){
            return "WHITE";
        }
        return "";
    }
}
