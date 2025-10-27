package chess;

import java.util.HashSet;
import java.util.Set;

public class Pawn extends Piece {
    private boolean hasMoved = false;

    public Pawn(Color color, Position position) {
        super(color, position);
    }

    @Override
    public Set<Position> getPossibleMoves() {
        Set<Position> moves = new HashSet<>();
        int direction = (color == Color.WHITE) ? 1 : -1;

        // Forward move
        Position oneStep = new Position(position.x(), position.y() + direction);
        if (oneStep.onBoard() && board.getPiece(oneStep) == null) {
            moves.add(oneStep);

            // Initial two-step move
            if (!hasMoved) {
                Position twoSteps = new Position(position.x(), position.y() + 2 * direction);
                if (twoSteps.onBoard() && board.getPiece(twoSteps) == null) {
                    // Check if the square in between is also empty
                    if (board.getPiece(oneStep) == null) {
                        moves.add(twoSteps);
                    }
                }
            }
        }

        // Diagonal captures
        Position captureLeft = new Position(position.x() - 1, position.y() + direction);
        Position captureRight = new Position(position.x() + 1, position.y() + direction);
        
        if (captureLeft.onBoard()) {
            Piece leftPiece = board.getPiece(captureLeft);
            if (leftPiece != null && leftPiece.getColor() != this.color) {
                moves.add(captureLeft);
            }
        }
        if (captureRight.onBoard()) {
            Piece rightPiece = board.getPiece(captureRight);
            if (rightPiece != null && rightPiece.getColor() != this.color) {
                moves.add(captureRight);
            }
        }

        // Add en passant captures
        if (board.getEnPassantTarget() != null) {
            Position enPassantPos = board.getEnPassantTarget();
            if (Math.abs(enPassantPos.x() - position.x()) == 1 && 
                enPassantPos.y() == position.y() + direction) {
                moves.add(enPassantPos);
            }
        }

        return moves;
    }

    @Override
    public void setPosition(Position position) {
        super.setPosition(position);
        hasMoved = true;
    }
}