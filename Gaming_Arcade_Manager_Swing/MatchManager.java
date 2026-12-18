// Coordinates match completion, history, and score updates.
public class MatchManager {
    private Playerlinkedlist playerList;
    private MatchStack history;
    private int nextMatchID;

    public MatchManager(Playerlinkedlist playerList, MatchStack history) {
        if (playerList == null || history == null) {
            throw new IllegalArgumentException("Player list and match history cannot be null.");
        }
        this.playerList = playerList;
        this.history = history;
        nextMatchID = 1;
    }

    public void completeMatch(int player1ID, int player2ID, int winnerID, int points) {
        if (points <= 0) {
            System.out.println("Points must be positive!");
            return;
        }
        if (player1ID == player2ID) {
            System.out.println("Players cannot play against themselves!");
            return;
        }

        Player p1 = playerList.searchPlayer(player1ID);
        Player p2 = playerList.searchPlayer(player2ID);
        if (p1 == null || p2 == null) {
            System.out.println("One or both players were not found!");
            return;
        }
        if (winnerID != player1ID && winnerID != player2ID) {
            System.out.println("Winner ID must belong to one of the two players!");
            return;
        }
        if (history.isFull()) {
            System.out.println("Cannot save match. Match history is full!");
            return;
        }

        int currentWinnerScore = (winnerID == player1ID) ? p1.getScore() : p2.getScore();
        if (points > Integer.MAX_VALUE - currentWinnerScore) {
            System.out.println("Score is too large. Match was not recorded.");
            return;
        }

        Match match = new Match(nextMatchID, p1, p2, points);
        match.completeMatch(winnerID, points);

        // Save before changing scores so a failed push cannot leave scores changed.
        if (!history.push(match)) return;

        p1.setScore(match.getNewScore1());
        p2.setScore(match.getNewScore2());
        nextMatchID++;

        System.out.println("Match completed successfully!");
        match.displayMatch();
    }

    public void undoLastMatch() {
        Match lastMatch = history.pop();
        if (lastMatch != null) lastMatch.undoMatch();
    }

    public void displayMatchHistory() {
        history.displayHistory();
    }

    public void displayLatestMatch() {
        Match latest = history.peek();
        if (latest != null) latest.displayMatch();
    }
}
