package chess;

import java.util.*;
import java.io.*;

public class Board {
    public static final String INITIAL_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
    private final Piece[][] squares;
    private Color currentTurn;
    private Position enPassantTarget;
    private boolean[] castlingRights; // [WHITE_KINGSIDE, WHITE_QUEENSIDE, BLACK_KINGSIDE, BLACK_QUEENSIDE]
    private int halfMoveClock;
    private int fullMoveNumber;
    private final Stack<GameState> moveHistory;
    private final List<String> algebraicMoveHistory;

    public Board() {
        squares = new Piece[8][8];
        currentTurn = Color.WHITE;
        castlingRights = new boolean[]{true, true, true, true};
        moveHistory = new Stack<>();
        algebraicMoveHistory = new ArrayList<>();
        halfMoveClock = 0;
        fullMoveNumber = 1;
        setupInitialPosition();
    }

    public Board(String fen) {
        squares = new Piece[8][8];
        moveHistory = new Stack<>();
        algebraicMoveHistory = new ArrayList<>();
        loadFromFEN(fen);
    }

    private void setupInitialPosition() {
        // Place pawns
        for (int x = 0; x < 8; x++) {
            Pawn whitePawn = new Pawn(Color.WHITE, new Position(x, 1));
            Pawn blackPawn = new Pawn(Color.BLACK, new Position(x, 6));
            whitePawn.setBoard(this);
            blackPawn.setBoard(this);
            squares[x][1] = whitePawn;
            squares[x][6] = blackPawn;
        }

        // Place other pieces
        setupPieces(0, Color.WHITE);
        setupPieces(7, Color.BLACK);
    }

    private void setupPieces(int row, Color color) {
        Piece[] pieces = new Piece[] {
            new Rook(color, new Position(0, row)),
            new Knight(color, new Position(1, row)),
            new Bishop(color, new Position(2, row)),
            new Queen(color, new Position(3, row)),
            new King(color, new Position(4, row)),
            new Bishop(color, new Position(5, row)),
            new Knight(color, new Position(6, row)),
            new Rook(color, new Position(7, row))
        };

        for (int x = 0; x < 8; x++) {
            pieces[x].setBoard(this);
            squares[x][row] = pieces[x];
        }
    }

    private MoveResult handleCastling(King king, Position from, Position to) {
        if (isInCheck(currentTurn)) {
            return new MoveResult(false, "", false, false, false, false);
        }

        int direction = to.x() > from.x() ? 1 : -1;
        Position rookFrom = new Position(direction == 1 ? 7 : 0, from.y());
        Position rookTo = new Position(from.x() + direction, from.y());
        
        // Check if castling is allowed
        if (king.hasMoved() || !canCastle(direction == 1, currentTurn)) {
            return new MoveResult(false, "", false, false, false, false);
        }

        // Check if path is clear and safe
        for (int x = from.x() + direction; x != rookFrom.x(); x += direction) {
            Position pos = new Position(x, from.y());
            if (squares[x][from.y()] != null || isSquareAttacked(pos, currentTurn)) {
                return new MoveResult(false, "", false, false, false, false);
            }
        }

        // Move both pieces
        Piece rook = squares[rookFrom.x()][rookFrom.y()];
        GameState state = executeMove(from, to, king, null, false, true, null, null);
        squares[rookTo.x()][rookTo.y()] = rook;
        squares[rookFrom.x()][rookFrom.y()] = null;
        rook.setPosition(rookTo);
        
        moveHistory.push(state);
        updateGameState(king, from, to);
        
        String notation = direction == 1 ? "O-O" : "O-O-O";
        boolean isInCheck = isInCheck(currentTurn);
        
        if (isCheckmate()) {
            notation += "#";
        } else if (isInCheck) {
            notation += "+";
        }
        
        algebraicMoveHistory.add(notation);
        
        return new MoveResult(true, notation, isInCheck, isCheckmate(), isStalemate(), false);
    }

    private boolean canCastle(boolean kingSide, Color color) {
        int index = color == Color.WHITE ? (kingSide ? 0 : 1) : (kingSide ? 2 : 3);
        return castlingRights[index];
    }

    private MoveResult handleEnPassant(Pawn pawn, Position from, Position to) {
        Position capturedPawnPos = new Position(to.x(), from.y());
        Piece capturedPawn = squares[capturedPawnPos.x()][capturedPawnPos.y()];
        
        GameState state = executeMove(from, to, pawn, capturedPawn, true, false, null, null);
        squares[capturedPawnPos.x()][capturedPawnPos.y()] = null;
        
        moveHistory.push(state);
        updateGameState(pawn, from, to);
        
        String notation = generateAlgebraicNotation(pawn, from, to, true) + " e.p.";
        boolean isInCheck = isInCheck(currentTurn);
        
        if (isCheckmate()) {
            notation += "#";
        } else if (isInCheck) {
            notation += "+";
        }
        
        algebraicMoveHistory.add(notation);
        
        return new MoveResult(true, notation, isInCheck, isCheckmate(), isStalemate(), false);
    }

    private MoveResult handlePawnPromotion(Pawn pawn, Position from, Position to, char promotionPiece) {
        Piece capturedPiece = squares[to.x()][to.y()];
        Piece promotedPiece = createPromotionPiece(promotionPiece, currentTurn, to);
        
        if (promotedPiece == null) {
            return new MoveResult(false, "", false, false, false, false);
        }

        GameState state = executeMove(from, to, pawn, capturedPiece, false, false, promotedPiece, null);
        squares[to.x()][to.y()] = promotedPiece;
        
        moveHistory.push(state);
        updateGameState(promotedPiece, from, to);
        
        String notation = generateAlgebraicNotation(pawn, from, to, capturedPiece != null) + 
                         "=" + Character.toUpperCase(promotionPiece);
        boolean isInCheck = isInCheck(currentTurn);
        
        if (isCheckmate()) {
            notation += "#";
        } else if (isInCheck) {
            notation += "+";
        }
        
        algebraicMoveHistory.add(notation);
        
        return new MoveResult(true, notation, isInCheck, isCheckmate(), isStalemate(), true);
    }

    private Piece createPromotionPiece(char type, Color color, Position position) {
        Piece piece = switch (Character.toLowerCase(type)) {
            case 'q' -> new Queen(color, position);
            case 'r' -> new Rook(color, position);
            case 'b' -> new Bishop(color, position);
            case 'n' -> new Knight(color, position);
            default -> null;
        };
        if (piece != null) {
            piece.setBoard(this);
        }
        return piece;
    }

    private GameState executeMove(Position from, Position to, Piece piece, Piece capturedPiece,
                                boolean isEnPassant, boolean isCastling, Piece promotedTo,
                                Position enPassantTarget) {
        // Update piece position
        squares[to.x()][to.y()] = piece;
        squares[from.x()][from.y()] = null;
        piece.setPosition(to);

        // Switch turns
        currentTurn = (currentTurn == Color.WHITE) ? Color.BLACK : Color.WHITE;

        return new GameState(from, to, piece, capturedPiece, isEnPassant, isCastling,
                           promotedTo, enPassantTarget);
    }

    private void updateGameState(Piece piece, Position from, Position to) {
        // Update en passant target
        if (piece instanceof Pawn && Math.abs(to.y() - from.y()) == 2) {
            enPassantTarget = new Position(to.x(), (from.y() + to.y()) / 2);
        } else {
            enPassantTarget = null;
        }

        // Update castling rights
        if (piece instanceof King) {
            if (piece.getColor() == Color.WHITE) {
                castlingRights[0] = castlingRights[1] = false;
            } else {
                castlingRights[2] = castlingRights[3] = false;
            }
        } else if (piece instanceof Rook) {
            if (from.y() == 0) {
                if (from.x() == 0) castlingRights[1] = false;
                if (from.x() == 7) castlingRights[0] = false;
            } else if (from.y() == 7) {
                if (from.x() == 0) castlingRights[3] = false;
                if (from.x() == 7) castlingRights[2] = false;
            }
        }

        // Update move counters
        if (piece instanceof Pawn || squares[to.x()][to.y()] != null) {
            halfMoveClock = 0;
        } else {
            halfMoveClock++;
        }

        if (currentTurn == Color.BLACK) {
            fullMoveNumber++;
        }
    }

    public MoveResult makeMove(Position from, Position to, char promotionPiece) {
        if (!from.onBoard() || !to.onBoard()) {
            return new MoveResult(false, "", false, false, false, false);
        }

        Piece piece = getPiece(from);
        if (piece == null || piece.getColor() != currentTurn) {
            return new MoveResult(false, "", false, false, false, false);
        }

        // Special moves handling
        if (piece instanceof King && Math.abs(to.x() - from.x()) == 2) {
            return handleCastling((King)piece, from, to);
        }

        if (piece instanceof Pawn) {
            if (isEnPassantCapture((Pawn)piece, from, to)) {
                return handleEnPassant((Pawn)piece, from, to);
            }
            if (isPawnPromotion((Pawn)piece, to)) {
                return handlePawnPromotion((Pawn)piece, from, to, promotionPiece);
            }
        }

        // Regular move
        if (!isValidMove(from, to)) {
            return new MoveResult(false, "", false, false, false, false);
        }

        // Make the move
        GameState state = executeMove(from, to, piece, getPiece(to), false, false, null, null);
        moveHistory.push(state);

        // Update game state
        updateGameState(piece, from, to);

        // Generate algebraic notation
        String notation = generateAlgebraicNotation(piece, from, to, getPiece(to) != null);
        
        // Add check/checkmate symbols if needed
        boolean isInCheck = isInCheck(currentTurn);
        boolean isCheckmate = isCheckmate();
        boolean isStalemate = isStalemate();
        
        if (isCheckmate) {
            notation += "#";
        } else if (isInCheck) {
            notation += "+";
        }
        
        // Store the move in history
        algebraicMoveHistory.add(notation);

        return new MoveResult(true, notation, isInCheck, isCheckmate, isStalemate, false);
    }

    public boolean isValidMove(Position from, Position to) {
        Piece piece = getPiece(from);
        if (piece == null) {
            return false;
        }

        // Check if the target square is occupied by a piece of the same color
        Piece targetPiece = getPiece(to);
        if (targetPiece != null && targetPiece.getColor() == piece.getColor()) {
            return false;
        }

        // Get all possible moves for this piece
        Set<Position> possibleMoves = piece.getPossibleMoves();

        // Check if the move is in the possible moves list and doesn't put own king in check
        return possibleMoves.contains(to) && !wouldBeInCheck(from, to, piece.getColor());
    }

    private boolean wouldBeInCheck(Position from, Position to, Color color) {
        // Make a temporary move
        Piece piece = squares[from.x()][from.y()];
        Piece capturedPiece = squares[to.x()][to.y()];
        squares[to.x()][to.y()] = piece;
        squares[from.x()][from.y()] = null;

        // Check if the king would be in check
        boolean inCheck = isInCheck(color);

        // Undo the move
        squares[from.x()][from.y()] = piece;
        squares[to.x()][to.y()] = capturedPiece;

        return inCheck;
    }

    public boolean isInCheck(Color color) {
        Position kingPosition = findKing(color);
        if (kingPosition == null) {
            return false;
        }

        return isSquareAttacked(kingPosition, color);
    }

    private Position findKing(Color color) {
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Piece piece = squares[x][y];
                if (piece instanceof King && piece.getColor() == color) {
                    return new Position(x, y);
                }
            }
        }
        return null;
    }

    public Piece getPiece(Position position) {
        return squares[position.x()][position.y()];
    }
    
    public boolean isSquareAttacked(Position square, Color defendingColor) {
        Color attackingColor = (defendingColor == Color.WHITE) ? Color.BLACK : Color.WHITE;
        int sx = square.x();
        int sy = square.y();

        // Pawn attacks
        if (attackingColor == Color.WHITE) {
            int py = sy - 1;
            if (py >= 0) {
                if (sx - 1 >= 0) {
                    Piece p = squares[sx - 1][py];
                    if (p instanceof Pawn && p.getColor() == Color.WHITE) return true;
                }
                if (sx + 1 < 8) {
                    Piece p = squares[sx + 1][py];
                    if (p instanceof Pawn && p.getColor() == Color.WHITE) return true;
                }
            }
        } else {
            int py = sy + 1;
            if (py < 8) {
                if (sx - 1 >= 0) {
                    Piece p = squares[sx - 1][py];
                    if (p instanceof Pawn && p.getColor() == Color.BLACK) return true;
                }
                if (sx + 1 < 8) {
                    Piece p = squares[sx + 1][py];
                    if (p instanceof Pawn && p.getColor() == Color.BLACK) return true;
                }
            }
        }

        // Knight attacks
        int[][] knightOffsets = {{1,2},{2,1},{2,-1},{1,-2},{-1,-2},{-2,-1},{-2,1},{-1,2}};
        for (int[] off : knightOffsets) {
            int nx = sx + off[0], ny = sy + off[1];
            if (nx >= 0 && nx < 8 && ny >= 0 && ny < 8) {
                Piece p = squares[nx][ny];
                if (p instanceof Knight && p.getColor() == attackingColor) return true;
            }
        }

        // King attacks (adjacent squares)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                int nx = sx + dx, ny = sy + dy;
                if (nx >= 0 && nx < 8 && ny >= 0 && ny < 8) {
                    Piece p = squares[nx][ny];
                    if (p instanceof King && p.getColor() == attackingColor) return true;
                }
            }
        }

        // Check sliding piece attacks (Rook/Queen for orthogonal, Bishop/Queen for diagonal)
        int[][] orthogonalDirections = {{1,0}, {-1,0}, {0,1}, {0,-1}};
        int[][] diagonalDirections = {{1,1}, {1,-1}, {-1,1}, {-1,-1}};

        // Check orthogonal attacks (Rook, Queen)
        for (int[] dir : orthogonalDirections) {
            int nx = sx + dir[0], ny = sy + dir[1];
            while (nx >= 0 && nx < 8 && ny >= 0 && ny < 8) {
                Piece p = squares[nx][ny];
                if (p != null) {
                    if (p.getColor() == attackingColor && 
                        (p instanceof Rook || p instanceof Queen)) {
                        return true;
                    }
                    break; // Stop checking this direction if blocked
                }
                nx += dir[0];
                ny += dir[1];
            }
        }

        // Check diagonal attacks (Bishop, Queen)
        for (int[] dir : diagonalDirections) {
            int nx = sx + dir[0], ny = sy + dir[1];
            while (nx >= 0 && nx < 8 && ny >= 0 && ny < 8) {
                Piece p = squares[nx][ny];
                if (p != null) {
                    if (p.getColor() == attackingColor && 
                        (p instanceof Bishop || p instanceof Queen)) {
                        return true;
                    }
                    break; // Stop checking this direction if blocked
                }
                nx += dir[0];
                ny += dir[1];
            }
        }

        return false;
    }

    private boolean isCheckmate() {
        if (!isInCheck(currentTurn)) {
            return false;
        }
        return !hasLegalMoves();
    }

    private boolean isStalemate() {
        if (isInCheck(currentTurn)) {
            return false;
        }
        return !hasLegalMoves();
    }

    private boolean hasLegalMoves() {
        // For each piece of the side to move, simulate each possible move and
        // check whether after the move the king is still in check. We perform a
        // direct board simulation (updating the squares and the moved piece's
        // position) and then restore state. This is more robust than relying
        // solely on getPossibleMoves()/isValidMove which may not update
        // piece.position during temporary checks.
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Piece piece = squares[x][y];
                if (piece == null || piece.getColor() != currentTurn) continue;

                Position from = new Position(x, y);
                Set<Position> moves = piece.getPossibleMoves();
                for (Position to : moves) {
                    // quick filter: can't capture own piece
                    Piece target = squares[to.x()][to.y()];
                    if (target != null && target.getColor() == piece.getColor()) continue;

                    // Save state
                    Piece originalFromPiece = piece;
                    Piece originalToPiece = target;
                    Position originalPos = piece.getPosition();

                    // Make temporary move
                    squares[to.x()][to.y()] = piece;
                    squares[from.x()][from.y()] = null;
                    piece.setPosition(to);

                    boolean kingSafe = !isInCheck(piece.getColor());

                    // Undo move
                    piece.setPosition(originalPos);
                    squares[from.x()][from.y()] = originalFromPiece;
                    squares[to.x()][to.y()] = originalToPiece;

                    if (kingSafe) return true;
                }
            }
        }
        return false;
    }

    private boolean isEnPassantCapture(Pawn pawn, Position from, Position to) {
        return enPassantTarget != null && to.equals(enPassantTarget) &&
               Math.abs(to.x() - from.x()) == 1 && Math.abs(to.y() - from.y()) == 1;
    }

    private boolean isPawnPromotion(Pawn pawn, Position to) {
        return (pawn.getColor() == Color.WHITE && to.y() == 7) ||
               (pawn.getColor() == Color.BLACK && to.y() == 0);
    }

    private String generateAlgebraicNotation(Piece piece, Position from, Position to, boolean isCapture) {
        if (piece instanceof King && Math.abs(to.x() - from.x()) == 2) {
            return to.x() > from.x() ? "O-O" : "O-O-O";
        }

        StringBuilder notation = new StringBuilder();
        
        if (!(piece instanceof Pawn)) {
            notation.append(getPieceChar(piece));
            
            // Disambiguation
            boolean needFile = false;
            boolean needRank = false;
            
            for (int x = 0; x < 8; x++) {
                for (int y = 0; y < 8; y++) {
                    if (x == from.x() && y == from.y()) continue;
                    
                    Piece other = squares[x][y];
                    if (other != null && other.getClass() == piece.getClass() && 
                        other.getColor() == piece.getColor()) {
                        Set<Position> moves = other.getPossibleMoves();
                        if (moves.contains(to)) {
                            if (x == from.x()) needRank = true;
                            if (y == from.y()) needFile = true;
                            else needFile = true;
                        }
                    }
                }
            }
            
            if (needFile) notation.append((char)('a' + from.x()));
            if (needRank) notation.append(from.y() + 1);
        } else if (isCapture) {
            notation.append((char)('a' + from.x()));
        }
        
        if (isCapture) notation.append('x');
        
        notation.append((char)('a' + to.x()))
                .append(to.y() + 1);
        
        return notation.toString();
    }

    public boolean undoLastMove() {
        if (moveHistory.isEmpty()) {
            return false;
        }

        GameState state = moveHistory.pop();
        if (!algebraicMoveHistory.isEmpty()) {
            algebraicMoveHistory.remove(algebraicMoveHistory.size() - 1);
        }
        
        Position from = state.getFrom();
        Position to = state.getTo();
        Piece piece = state.getMovedPiece();
        Piece capturedPiece = state.getCapturedPiece();

        // Restore pieces
        squares[from.x()][from.y()] = piece;
        squares[to.x()][to.y()] = capturedPiece;
        piece.setPosition(from);

        // Handle special moves
        if (state.isEnPassant()) {
            squares[to.x()][from.y()] = capturedPiece;
            squares[to.x()][to.y()] = null;
        } else if (state.isCastling()) {
            int rookFromX = to.x() > from.x() ? 7 : 0;
            int rookToX = to.x() > from.x() ? 5 : 3;
            Piece rook = squares[rookToX][from.y()];
            squares[rookFromX][from.y()] = rook;
            squares[rookToX][from.y()] = null;
            if (rook != null) rook.setPosition(new Position(rookFromX, from.y()));
        }

        // Switch turns back
        currentTurn = (currentTurn == Color.WHITE) ? Color.BLACK : Color.WHITE;
        return true;
    }

    public List<String> getMoveHistory() {
        return new ArrayList<>(algebraicMoveHistory);
    }

    public boolean saveToFile(String filename) throws IOException {
        SaveData data = new SaveData(generateFEN(), getMoveHistory(), new ArrayList<>(moveHistory));
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(data);
            return true;
        }
    }

    public boolean loadFromFile(String filename) throws IOException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filename))) {
            SaveData data = (SaveData) in.readObject();
            loadFromFEN(data.getFen());
            // Restore move history
            moveHistory.clear();
            moveHistory.addAll(data.getGameStates());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private String generateFEN() {
        StringBuilder fen = new StringBuilder();
        
        // Piece placement
        for (int y = 7; y >= 0; y--) {
            int emptyCount = 0;
            for (int x = 0; x < 8; x++) {
                Piece piece = squares[x][y];
                if (piece == null) {
                    emptyCount++;
                } else {
                    if (emptyCount > 0) {
                        fen.append(emptyCount);
                        emptyCount = 0;
                    }
                    char pieceChar = getPieceChar(piece);
                    fen.append(piece.getColor() == Color.WHITE ? 
                             Character.toUpperCase(pieceChar) : pieceChar);
                }
            }
            if (emptyCount > 0) {
                fen.append(emptyCount);
            }
            if (y > 0) fen.append('/');
        }
        
        // Active color
        fen.append(' ').append(currentTurn == Color.WHITE ? 'w' : 'b');
        
        // Castling availability
        fen.append(' ');
        boolean hasCastling = false;
        if (castlingRights[0]) { fen.append('K'); hasCastling = true; }
        if (castlingRights[1]) { fen.append('Q'); hasCastling = true; }
        if (castlingRights[2]) { fen.append('k'); hasCastling = true; }
        if (castlingRights[3]) { fen.append('q'); hasCastling = true; }
        if (!hasCastling) fen.append('-');
        
        // En passant target square
        fen.append(' ').append(enPassantTarget != null ? 
                              enPassantTarget.toAlgebraic() : "-");
        
        // Halfmove clock and fullmove number
        fen.append(' ').append(halfMoveClock)
           .append(' ').append(fullMoveNumber);
        
        return fen.toString();
    }

    private void loadFromFEN(String fen) {
        String[] parts = fen.split(" ");
        if (parts.length != 6) {
            throw new IllegalArgumentException("Invalid FEN string");
        }
        
        // Clear the board
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                squares[x][y] = null;
            }
        }
        
        // Piece placement
        String[] rows = parts[0].split("/");
        for (int y = 7; y >= 0; y--) {
            int x = 0;
            for (char c : rows[7-y].toCharArray()) {
                if (Character.isDigit(c)) {
                    x += Character.getNumericValue(c);
                } else {
                    Color color = Character.isUpperCase(c) ? Color.WHITE : Color.BLACK;
                    Piece piece = createPiece(Character.toLowerCase(c), color, new Position(x, y));
                    if (piece != null) {
                        piece.setBoard(this);
                        squares[x][y] = piece;
                    }
                    x++;
                }
            }
        }
        
        // Active color
        currentTurn = parts[1].equals("w") ? Color.WHITE : Color.BLACK;
        
        // Castling availability
        castlingRights = new boolean[]{
            parts[2].contains("K"),
            parts[2].contains("Q"),
            parts[2].contains("k"),
            parts[2].contains("q")
        };
        
        // En passant target square
        enPassantTarget = parts[3].equals("-") ? null : Position.fromAlgebraic(parts[3]);
        
        // Move counts
        halfMoveClock = Integer.parseInt(parts[4]);
        fullMoveNumber = Integer.parseInt(parts[5]);
    }

    private Piece createPiece(char type, Color color, Position position) {
        return switch (type) {
            case 'p' -> new Pawn(color, position);
            case 'n' -> new Knight(color, position);
            case 'b' -> new Bishop(color, position);
            case 'r' -> new Rook(color, position);
            case 'q' -> new Queen(color, position);
            case 'k' -> new King(color, position);
            default -> null;
        };
    }

    public boolean isGameOver() {
        // Check if current player has any legal moves
        for (int fromX = 0; fromX < 8; fromX++) {
            for (int fromY = 0; fromY < 8; fromY++) {
                Piece piece = squares[fromX][fromY];
                if (piece != null && piece.getColor() == currentTurn) {
                    for (Position to : piece.getPossibleMoves()) {
                        if (isValidMove(new Position(fromX, fromY), to)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true; // No legal moves available - either checkmate or stalemate
    }

    public Color getCurrentTurn() {
        return currentTurn;
    }

    public Position getEnPassantTarget() {
        return enPassantTarget;
    }
    
    public GameState getLastMove() {
        return moveHistory.isEmpty() ? null : moveHistory.peek();
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("  a b c d e f g h\n");
        for (int y = 7; y >= 0; y--) {
            sb.append(y + 1).append(" ");
            for (int x = 0; x < 8; x++) {
                Piece piece = squares[x][y];
                if (piece == null) {
                    sb.append(". ");
                } else {
                    char pieceChar = getPieceChar(piece);
                    sb.append(piece.getColor() == Color.WHITE ? 
                             Character.toUpperCase(pieceChar) : 
                             Character.toLowerCase(pieceChar))
                      .append(" ");
                }
            }
            sb.append(y + 1).append("\n");
        }
        sb.append("  a b c d e f g h");
        return sb.toString();
    }

    private char getPieceChar(Piece piece) {
        if (piece instanceof Pawn) return 'p';
        if (piece instanceof Knight) return 'n';
        if (piece instanceof Bishop) return 'b';
        if (piece instanceof Rook) return 'r';
        if (piece instanceof Queen) return 'q';
        if (piece instanceof King) return 'k';
        return '?';
    }
}