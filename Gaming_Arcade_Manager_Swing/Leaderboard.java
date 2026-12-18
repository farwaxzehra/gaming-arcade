// ==========================================
// FILE 5: Leaderboard.java
// PURPOSE: Bubble Sort and Leaderboard
// ==========================================

public class Leaderboard {

    // BUBBLE SORT IN DESCENDING ORDER
    public void bubbleSort(Player[] players) {

        int n = players.length;

        // Outer loop controls number of passes
        for (int i = 0; i < n - 1; i++) {

            // Inner loop compares adjacent players
            for (int j = 0; j < n - i - 1; j++) {

                // Check if current score is smaller
                // than the next player's score
                if (players[j].getScore()
                        < players[j + 1].getScore()) {

                    // Store current player temporarily
                    Player temp = players[j];

                    // Swap the two players
                    players[j] = players[j + 1];

                    players[j + 1] = temp;
                }
            }
        }

        System.out.println("Players sorted successfully!");
    }

    // DISPLAY LEADERBOARD
    public void displayLeaderboard(Player[] players) {

        if (players == null || players.length == 0) {

            System.out.println("No players available!");

            return;
        }

        // Sort players before displaying
        bubbleSort(players);

        System.out.println("\n========== LEADERBOARD ==========");

        System.out.printf("%-10s %-15s %-10s%n",
                "Rank", "Player", "Score");

        System.out.println("----------------------------------");

        // Display sorted players
        for (int i = 0; i < players.length; i++) {

            System.out.printf("%-10d %-15s %-10d%n",
                    i + 1,
                    players[i].getName(),
                    players[i].getScore());
        }

        System.out.println("==================================");
    }
    public void displayLeaderboard(Playerlinkedlist list) {

    Player[] players = list.getPlayersArray();

    displayLeaderboard(players);
}
}