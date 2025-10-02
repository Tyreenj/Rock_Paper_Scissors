import java.util.Random;

/**
 * Random strategy: computer picks Rock, Paper, or Scissors at random.
 */
public class RandomStrategy implements Strategy {

    private Random rand = new Random();

    @Override
    public String getMove(String playerMove) {
        int choice = rand.nextInt(3);
        switch (choice) {
            case 0: return "Rock";
            case 1: return "Paper";
            default: return "Scissors";
        }
    }
}
