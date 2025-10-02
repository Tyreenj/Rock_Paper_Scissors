/**
 * Strategy interface for computer move selection in Rock Paper Scissors.
 */
public interface Strategy {
    /**
     * Gets the computer's move based on the given player move.
     *
     * @param playerMove the player's most recent move
     * @return the computer's chosen move ("Rock", "Paper", or "Scissors")
     */
    String getMove(String playerMove);
}
