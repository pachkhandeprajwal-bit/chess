package chess;
public record Position(int x, int y) {
    // x: file 0..7 (a..h), y: rank 0..7 (1..8 -> y=0 is rank1)
    public boolean onBoard() { return x>=0 && x<8 && y>=0 && y<8; }
    public String toAlgebraic() { return "" + (char)('a'+x) + (y+1); }
    public static Position fromAlgebraic(String s) {
        if (s == null || s.length() < 2) return null;
        int x = s.charAt(0) - 'a';
        int y = Character.getNumericValue(s.charAt(1)) - 1;
        Position p = new Position(x,y);
        return p.onBoard() ? p : null;
    }
}