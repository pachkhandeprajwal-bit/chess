package chess;

import java.util.Set;

public abstract class Piece {
    protected final Color color;
    protected Position position;
    protected Board board;  // Reference to the board for move validation

    public Piece(Color color, Position position) {
        this.color = color;
        this.position = position;
    }

    public Color getColor() {
        return color;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public void setBoard(Board board) {
        this.board = board;
    }

    // Abstract method to get all possible moves for the piece
    public abstract Set<Position> getPossibleMoves();

    // Method to check if a move to target position is valid
    public boolean isValidMove(Position target) {
        if (!target.onBoard()) {
            return false;
        }

        // Can't move to a square occupied by own piece
        Piece targetPiece = board.getPiece(target);
        if (targetPiece != null && targetPiece.getColor() == this.color) {
            return false;
        }

        return getPossibleMoves().contains(target);
    }

    // Helper method to check if a path is clear
    protected boolean isPathClear(Position target) {
        int dx = Integer.compare(target.x(), position.x());
        int dy = Integer.compare(target.y(), position.y());
        Position current = new Position(position.x() + dx, position.y() + dy);
        
        while (!current.equals(target)) {
            if (board.getPiece(current) != null) {
                return false;
            }
            current = new Position(current.x() + dx, current.y() + dy);
        }
        return true;
    }
}