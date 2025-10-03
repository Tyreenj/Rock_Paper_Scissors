import javax.swing.*;
import java.awt.*;
import java.util.Random;

/**
 * Rock Paper Scissors Game with Strategy Pattern
 */
public class RockPaperScissorsFrame extends JFrame {

    // Labels
    JLabel playerWinsLbl;
    JLabel computerWinsLbl;
    JLabel tiesLbl;

    // Panels
    JPanel mainPanel;
    JPanel buttonPanel;
    JPanel statsPanel;
    JPanel scrollPanel;

    // Icons
    ImageIcon rockIcon;
    ImageIcon paperIcon;
    ImageIcon scissorsIcon;

    // Buttons
    JButton rockButton;
    JButton paperButton;
    JButton scissorsButton;
    JButton quitButton;

    // Stats
    JTextArea displayStats;
    JTextField playerWinsFld;
    JTextField computerWinsFld;
    JTextField tiesFld;

    Random rand = new Random();
    JScrollPane scroller;

    // Counters
    private int[] playerMoveCounts = new int[3]; // [rock, paper, scissors]
    private String lastPlayerMove = null;
    private int playerWins = 0;
    private int computerWins = 0;
    private int ties = 0;

    public RockPaperScissorsFrame() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        add(mainPanel);

        buttons();
        stats();
        scroll();

        setSize(800, 600);
        setTitle("Rock Paper Scissors");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void buttons() {
        buttonPanel = new JPanel();
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Choose Rock, Paper, or Scissors!"));

        // Rock button
        rockIcon = new ImageIcon("src/rocks.png");
        Image rockScaled = rockIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
        rockIcon = new ImageIcon(rockScaled);
        rockButton = new JButton(rockIcon);
        rockButton.setActionCommand("Rock");  // Important for ActionEvent
        buttonPanel.add(rockButton);

        // Paper button
        paperIcon = new ImageIcon("src/paper.png");
        Image paperScaled = paperIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);paperIcon = new ImageIcon(paperScaled);
        paperButton = new JButton(paperIcon);
        paperButton.setActionCommand("Paper");
        buttonPanel.add(paperButton);

        // Scissors button
        scissorsIcon = new ImageIcon("src/scissors.png");
        Image scissorsScaled = scissorsIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
        scissorsIcon = new ImageIcon(scissorsScaled);
        scissorsButton = new JButton(scissorsIcon);
        scissorsButton.setActionCommand("Scissors");
        buttonPanel.add(scissorsButton);

        java.awt.event.ActionListener moveListener = ae -> {
            String playerChoice = ae.getActionCommand();
            game(playerChoice);
        };

        rockButton.addActionListener(moveListener);
        paperButton.addActionListener(moveListener);
        scissorsButton.addActionListener(moveListener);

        mainPanel.add(buttonPanel, BorderLayout.NORTH);
    }

    private void scroll() {
        scrollPanel = new JPanel();
        displayStats = new JTextArea(15, 50);
        displayStats.setEditable(false);
        scroller = new JScrollPane(displayStats);

        scrollPanel.add(scroller);
        mainPanel.add(scrollPanel, BorderLayout.CENTER);
    }

    private void stats() {
        statsPanel = new JPanel();
        statsPanel.setLayout(new GridLayout(4, 2));

        playerWinsLbl = new JLabel("Player Wins:");
        computerWinsLbl = new JLabel("Computer Wins:");
        tiesLbl = new JLabel("Ties:");

        playerWinsFld = new JTextField("0", 5);
        playerWinsFld.setEditable(false);

        computerWinsFld = new JTextField("0", 5);
        computerWinsFld.setEditable(false);

        tiesFld = new JTextField("0", 5);
        tiesFld.setEditable(false);

        quitButton = new JButton("Quit");
        quitButton.addActionListener(e -> System.exit(0));

        statsPanel.add(playerWinsLbl);
        statsPanel.add(playerWinsFld);
        statsPanel.add(computerWinsLbl);
        statsPanel.add(computerWinsFld);
        statsPanel.add(tiesLbl);
        statsPanel.add(tiesFld);
        statsPanel.add(new JLabel(""));
        statsPanel.add(quitButton);

        mainPanel.add(statsPanel, BorderLayout.SOUTH);
    }

    private void game(String playerChoice) {
        // Track player move
        if (playerChoice.equals("Rock")) playerMoveCounts[0]++;
        if (playerChoice.equals("Paper")) playerMoveCounts[1]++;
        if (playerChoice.equals("Scissors")) playerMoveCounts[2]++;
        lastPlayerMove = playerChoice;

        // Pick strategy
        int roll = rand.nextInt(100) + 1;
        Strategy strategy;
        if (roll <= 10) {
            strategy = new Cheat();
        } else if (roll <= 30) {
            strategy = new LeastUsed();
        } else if (roll <= 50) {
            strategy = new MostUsed();
        } else if (roll <= 70) {
            strategy = new LastUsed();
        } else {
            strategy = new RandomStrategy();
        }

        String computerMove = strategy.getMove(playerChoice);

        // Decide winner
        String result;
        if (playerChoice.equals(computerMove)) {
            result = "Tie!";
            ties++;
        } else if (
                (playerChoice.equals("Rock") && computerMove.equals("Scissors")) ||
                        (playerChoice.equals("Paper") && computerMove.equals("Rock")) ||
                        (playerChoice.equals("Scissors") && computerMove.equals("Paper"))
        ) {
            result = playerChoice + " beats " + computerMove + " (Player Wins!)";
            playerWins++;
        } else {
            result = computerMove + " beats " + playerChoice + " (Computer Wins!)";
            computerWins++;
        }

        // Log the round
        displayStats.append(result + " Computer Strategy: " + strategy.getClass().getSimpleName() + "\n");

        // Update stats
        playerWinsFld.setText(String.valueOf(playerWins));
        computerWinsFld.setText(String.valueOf(computerWins));
        tiesFld.setText(String.valueOf(ties));
    }

    /** Inner strategy classes **/
    /**
     * Strategy that counters the player's least used move.
     */
    class LeastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            int rockCount = playerMoveCounts[0];
            int paperCount = playerMoveCounts[1];
            int scissorsCount = playerMoveCounts[2];

            // Determine least used move index
            int leastIndex;
            if (rockCount <= paperCount && rockCount <= scissorsCount) {
                leastIndex = 0; // Rock least used
            } else if (paperCount <= rockCount && paperCount <= scissorsCount) {
                leastIndex = 1; // Paper least used
            } else {
                leastIndex = 2; // Scissors least used
            }

            // Use switch to choose counter move
            switch (leastIndex) {
                case 0:
                    return "Paper";     // beats Rock
                case 1:
                    return "Scissors";  // beats Paper
                case 2:
                    return "Rock";      // beats Scissors
                default:
                    return "Rock";      // fallback
            }
        }
    }

    /**
     * Strategy that counters the player's most used move.
     */
    class MostUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            int rockCount = playerMoveCounts[0];
            int paperCount = playerMoveCounts[1];
            int scissorsCount = playerMoveCounts[2];

            // Determine most used move index
            int mostIndex;
            if (rockCount >= paperCount && rockCount >= scissorsCount) {
                mostIndex = 0; // Rock most used
            } else if (paperCount >= rockCount && paperCount >= scissorsCount) {
                mostIndex = 1; // Paper most used
            } else {
                mostIndex = 2; // Scissors most used
            }

            // Use switch to choose counter move
            switch (mostIndex) {
                case 0:
                    return "Paper";     // beats Rock
                case 1:
                    return "Scissors";  // beats Paper
                case 2:
                    return "Rock";      // beats Scissors
                default:
                    return "Rock";      // fallback
            }
        }
    }

    /**
     * Strategy that counters the player's last move.
     */
    class LastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (lastPlayerMove == null) {
                return "Rock"; // default on first round
            }

            switch (lastPlayerMove) {
                case "Rock":
                    return "Paper";
                case "Paper":
                    return "Scissors";
                case "Scissors":
                    return "Rock";
                default:
                    return "Rock";
            }
        }
    }
}