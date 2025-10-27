package chess;

import java.util.HashSet;
import java.util.Set;

public class Rook extends Piece {
    private static final int[][] DIRECTIONS = {
        {0, -1}, {0, 1}, {-1, 0}, {1, 0}
    };
    private boolean hasMoved = false;

    public Rook(Color color, Position position) {
        super(color, position);
    }

    @Override
    public Set<Position> getPossibleMoves() {
        Set<Position> moves = new HashSet<>();
        
        for (int[] direction : DIRECTIONS) {
            int dx = direction[0];
            int dy = direction[1];
            
            for (int i = 1; i < 8; i++) {
                Position newPosition = new Position(
                    position.x() + dx * i,
                    position.y() + dy * i
                );
                if (!newPosition.onBoard()) {
                    break;
                }
                
                Piece piece = board.getPiece(newPosition);
                if (piece != null) {
                    if (piece.getColor() != this.color) {
                        moves.add(newPosition); // Can capture opponent's piece
                    }
                    break; // Can't move through pieces
                }
                moves.add(newPosition);
            }
        }

        return moves;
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