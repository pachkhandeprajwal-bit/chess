package chess;

import java.util.HashSet;
import java.util.Set;

public class King extends Piece {
    private static final int[][] DIRECTIONS = {
        {-1, -1}, {-1, 0}, {-1, 1},
        {0, -1},           {0, 1},
        {1, -1},  {1, 0},  {1, 1}
    };
    
    private static final int KINGSIDE_ROOK_FILE = 7;
    private static final int QUEENSIDE_ROOK_FILE = 0;
    private boolean hasMoved = false;

    public King(Color color, Position position) {
        super(color, position);
    }

    @Override
    public Set<Position> getPossibleMoves() {
        Set<Position> moves = new HashSet<>();
        
        // Normal moves in all 8 directions
        for (int[] direction : DIRECTIONS) {
            Position newPosition = new Position(
                position.x() + direction[0],
                position.y() + direction[1]
            );
            if (newPosition.onBoard()) {
                moves.add(newPosition);
            }
        }

        // Add castling moves if possible
        if (!hasMoved && !board.isInCheck(color)) {
            // Kingside castling
            if (canCastleKingside()) {
                moves.add(new Position(position.x() + 2, position.y()));
            }
            // Queenside castling
            if (canCastleQueenside()) {
                moves.add(new Position(position.x() - 2, position.y()));
            }
        }
        
        return moves;
    }

    private boolean canCastleKingside() {
        // Check if kingside rook is in place and hasn't moved
        Piece rook = board.getPiece(new Position(KINGSIDE_ROOK_FILE, position.y()));
        if (!(rook instanceof Rook) || ((Rook) rook).hasMoved()) {
            return false;
        }

        // Check if path is clear
        for (int x = position.x() + 1; x < KINGSIDE_ROOK_FILE; x++) {
            if (board.getPiece(new Position(x, position.y())) != null) {
                return false;
            }
            // Check if square is under attack
            if (board.isSquareAttacked(new Position(x, position.y()), color)) {
                return false;
            }
        }
        return true;
    }

    private boolean canCastleQueenside() {
        // Check if queenside rook is in place and hasn't moved
        Piece rook = board.getPiece(new Position(QUEENSIDE_ROOK_FILE, position.y()));
        if (!(rook instanceof Rook) || ((Rook) rook).hasMoved()) {
            return false;
        }

        // Check if path is clear
        for (int x = position.x() - 1; x > QUEENSIDE_ROOK_FILE; x--) {
            if (board.getPiece(new Position(x, position.y())) != null) {
                return false;
            }
            // Check if square is under attack
            if (board.isSquareAttacked(new Position(x, position.y()), color)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void setPosition(Position position) {
        super.setPosition(position);
        hasMoved = true;
    }

    public boolean hasMoved() {
        return hasMoved;
    }
}