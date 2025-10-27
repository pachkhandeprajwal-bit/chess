package chess;

public enum GameResult {
    WIN(1.0),
    LOSS(0.0),
    DRAW(0.5);
    
    private final double score;
    
    GameResult(double score) {
        this.score = score;
    }
    
    public double getScore() {
        return score;
    }
}