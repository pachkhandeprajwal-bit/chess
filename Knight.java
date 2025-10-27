package chess;

import java.util.HashSet;
import java.util.Set;

public class Knight extends Piece {
    private static final int[][] MOVES = {
        {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
        {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };

    public Knight(Color color, Position position) {
        super(color, position);
    }

    @Override
    public Set<Position> getPossibleMoves() {
        Set<Position> moves = new HashSet<>();
        
        for (int[] move : MOVES) {
            Position newPosition = new Position(
                position.x() + move[0],
                position.y() + move[1]
            );
            if (newPosition.onBoard()) {
                moves.add(newPosition);
            }
        }

        return moves;
    }
}