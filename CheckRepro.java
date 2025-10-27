package chess;

public class CheckRepro {
    public static void main(String[] args) {
        Board board = new Board();
        System.out.println("Initial board:\n" + board);

        // e2 to e4
        board.makeMove(new Position(4,1), new Position(4,3), ' ');
        System.out.println("After e2e4:\n" + board);

    // f7 to f5
    board.makeMove(new Position(5,6), new Position(5,4), ' ');
    System.out.println("After f7f5:\n" + board);

        // queen d1 to h5 (3,0 to 7,4)
        board.makeMove(new Position(3,0), new Position(7,4), ' ');
        System.out.println("After Qh5:\n" + board);

        boolean inCheck = board.isInCheck(Color.BLACK);
        System.out.println("Black king in check? " + inCheck);
    }
}