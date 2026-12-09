package websocket.messages;

import model.GameData;

public class LoadServerMessage extends ServerMessage{
    private GameData game;

    public LoadServerMessage(GameData game) {
        super(ServerMessageType.LOAD_GAME);
        this.game = game;
    }
}
