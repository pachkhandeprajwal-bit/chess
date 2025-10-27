package chess;

import java.io.Serializable;
import java.util.List;

public class SaveData implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String fen;
    private final List<String> moveHistory;
    private final List<GameState> gameStates;

    public SaveData(String fen, List<String> moveHistory, List<GameState> gameStates) {
        this.fen = fen;
        this.moveHistory = moveHistory;
        this.gameStates = gameStates;
    }

    public String getFen() {
        return fen;
    }

    public List<String> getMoveHistory() {
        return moveHistory;
    }

    public List<GameState> getGameStates() {
        return gameStates;
    }
}