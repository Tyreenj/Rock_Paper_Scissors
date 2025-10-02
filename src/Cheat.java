/**
 * Cheat strategy: always picks the move that beats the player’s choice.
 */
public class Cheat implements Strategy {

    @Override
    public String getMove(String playerMove) {
        switch (playerMove) {
            case "Rock": return "Paper";     // Paper beats Rock
            case "Paper": return "Scissors"; // Scissors beats Paper
            case "Scissors": return "Rock";  // Rock beats Scissors
            default: return "Rock";          // fallback
        }
    }
}
