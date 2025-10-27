package chess;

public class GameState {
    private final Position from;
    private final Position to;
    private final Piece movedPiece;
    private final Piece capturedPiece;
    private final boolean isEnPassant;
    private final boolean isCastling;
    private final Piece promotedTo;
    private final Position enPassantTarget;

    public GameState(Position from, Position to, Piece movedPiece, Piece capturedPiece,
                    boolean isEnPassant, boolean isCastling, Piece promotedTo,
                    Position enPassantTarget) {
        this.from = from;
        this.to = to;
        this.movedPiece = movedPiece;
        this.capturedPiece = capturedPiece;
        this.isEnPassant = isEnPassant;
        this.isCastling = isCastling;
        this.promotedTo = promotedTo;
        this.enPassantTarget = enPassantTarget;
    }

    // Getters
    public Position getFrom() { return from; }
    public Position getTo() { return to; }
    public Piece getMovedPiece() { return movedPiece; }
    public Piece getCapturedPiece() { return capturedPiece; }
    public boolean isEnPassant() { return isEnPassant; }
    public boolean isCastling() { return isCastling; }
    public Piece getPromotedTo() { return promotedTo; }
    public Position getEnPassantTarget() { return enPassantTarget; }
}