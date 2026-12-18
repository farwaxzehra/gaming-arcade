// Stores Match Information

public class Match {

    // Unique match ID
    private int matchID;

    // Players participating in the match
    private Player player1;
    private Player player2;

    // Scores before the match
    private int oldScore1;
    private int oldScore2;

    // Scores after the match
    private int newScore1;
    private int newScore2;

    // Name of winning player
    private String winner;

    // CONSTRUCTOR
    public Match(int matchID, Player player1,
                 Player player2, int points) {

        this.matchID = matchID;

        this.player1 = player1;
        this.player2 = player2;

        // Save previous scores
        oldScore1 = player1.getScore();
        oldScore2 = player2.getScore();

        // Initially, both new scores equal old scores
        newScore1 = oldScore1;
        newScore2 = oldScore2;

        winner = "Not decided";
    }

    // GETTER METHODS

    public int getMatchID() {

        return matchID;
    }

    public Player getPlayer1() {

        return player1;
    }

    public Player getPlayer2() {

        return player2;
    }

    public int getOldScore1() {

        return oldScore1;
    }

    public int getOldScore2() {

        return oldScore2;
    }

    public int getNewScore1() {

        return newScore1;
    }

    public int getNewScore2() {

        return newScore2;
    }

    public String getWinner() {

        return winner;
    }

    // RECORD THE WINNER AND UPDATED SCORES
    public void completeMatch(int winnerID, int points) {

        if (player1.getPlayerID() == winnerID) {

            winner = player1.getName();

            newScore1 = oldScore1 + points;

            newScore2 = oldScore2;
        }

        else if (player2.getPlayerID() == winnerID) {

            winner = player2.getName();

            newScore1 = oldScore1;

            newScore2 = oldScore2 + points;
        }
    }

    // RESTORE OLD SCORES FOR UNDO
    public void undoMatch() {

        player1.setScore(oldScore1);

        player2.setScore(oldScore2);

        System.out.println("Match " + matchID
                + " has been undone!");

        System.out.println("Previous scores restored.");
    }

    // DISPLAY MATCH DETAILS
    public void displayMatch() {

        System.out.println("\nMatch ID: " + matchID);

        System.out.println("Player 1: "
                + player1.getName());

        System.out.println("Player 2: "
                + player2.getName());

        System.out.println("Winner: " + winner);

        System.out.println("Previous Scores: "
                + oldScore1 + " - " + oldScore2);

        System.out.println("Updated Scores: "
                + newScore1 + " - " + newScore2);
    }
}
