package chess;

public class MoveResult {
    private final boolean success;
    private final String algebraicNotation;
    private final boolean isCheck;
    private final boolean isCheckmate;
    private final boolean isStalemate;
    private final boolean isPawnPromotion;

    public MoveResult(boolean success, String algebraicNotation, boolean isCheck, 
                     boolean isCheckmate, boolean isStalemate, boolean isPawnPromotion) {
        this.success = success;
        this.algebraicNotation = algebraicNotation;
        this.isCheck = isCheck;
        this.isCheckmate = isCheckmate;
        this.isStalemate = isStalemate;
        this.isPawnPromotion = isPawnPromotion;
    }

    public boolean isSuccess() { return success; }
    public String getAlgebraicNotation() { return algebraicNotation; }
    public boolean isCheck() { return isCheck; }
    public boolean isCheckmate() { return isCheckmate; }
    public boolean isStalemate() { return isStalemate; }
    public boolean isPawnPromotion() { return isPawnPromotion; }

    public boolean success() {
        // Backwards-compatible alias for isSuccess()
        return isSuccess();
    }
}