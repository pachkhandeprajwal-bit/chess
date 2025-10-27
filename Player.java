package chess;

public class Player {
    private String name;
    private double rating;
    private double ratingDeviation;
    private double volatility;
    private static final double INITIAL_RATING = 1000;
    private static final double INITIAL_RD = 350;  // Rating Deviation
    private static final double INITIAL_VOL = 0.06;
    
    public Player(String name) {
        this.name = name;
        this.rating = INITIAL_RATING;
        this.ratingDeviation = INITIAL_RD;
        this.volatility = INITIAL_VOL;
    }
    
    public String getName() {
        return name;
    }
    
    public double getRating() {
        return rating;
    }
    
    public int getDisplayRating() {
        return (int) Math.round(rating);
    }
    
    public double getRatingDeviation() {
        return ratingDeviation;
    }
    
    public void updateRating(Player opponent, GameResult result) {
        double q = Math.log(10) / 400;
        double g = 1 / Math.sqrt(1 + 3 * q * q * opponent.ratingDeviation * opponent.ratingDeviation / (Math.PI * Math.PI));
        double E = 1 / (1 + Math.pow(10, g * (opponent.rating - rating) / 400));
        double score = result.getScore();
        
        // Calculate new rating
        double dSquared = 1 / (q * q * g * g * E * (1 - E));
        double newRD = Math.sqrt(1 / (1 / (ratingDeviation * ratingDeviation) + 1 / dSquared));
        
        // Update rating
        rating = rating + q / (1 / (ratingDeviation * ratingDeviation)) * g * (score - E);
        ratingDeviation = newRD;
        
        // Update volatility (simplified)
        volatility = Math.max(0.05, volatility * 0.95);
        
        // Apply rating deviation decay
        ratingDeviation = Math.min(350, Math.sqrt(ratingDeviation * ratingDeviation + volatility * volatility));
    }
}