public class Main {
    private static final java.util.Scanner SCANNER = new java.util.Scanner(System.in);

    public static void main(String[] args) {
        // One source of truth: all registered players are stored in this linked list.
        Playerlinkedlist playerList = new Playerlinkedlist();

        // Default demo roster: 5 boys and 5 girls.
        playerList.addPlayer(new Player(101, "Ali", 50));
        playerList.addPlayer(new Player(102, "Ahmed", 70));
        playerList.addPlayer(new Player(103, "Sara", 90));
        playerList.addPlayer(new Player(104, "Ayesha", 80));
        playerList.addPlayer(new Player(105, "Abdullah", 60));
        playerList.addPlayer(new Player(106, "Bilal", 65));
        playerList.addPlayer(new Player(107, "Usman", 75));
        playerList.addPlayer(new Player(108, "Maira", 85));
        playerList.addPlayer(new Player(109, "Hira", 55));
        playerList.addPlayer(new Player(110, "Zoya", 95));

        CircularQueue waitingQueue = new CircularQueue(10);
        MatchStack matchHistory = new MatchStack(100);
        MatchManager matchManager = new MatchManager(playerList, matchHistory);
        Leaderboard leaderboard = new Leaderboard();
        teammanager teams = new teammanager();

        // Shared data file: the Swing UI (ArcadeUI) and this menu use the same file (arcade_data.txt).
        // If the file exists its data replaces the sample players above; otherwise it is created from them.
        DataStore.Data saved = DataStore.load();
        if (saved != null) {
            playerList = saved.players; waitingQueue = saved.queue; matchHistory = saved.history;
            matchManager = saved.matches; teams = saved.teams;
        } else {
            DataStore.save(playerList, waitingQueue, matchHistory, matchManager, teams, null);
        }

        int choice;
        do {
            // If the UI changed the data file while this menu was open, load the newest data.
            if (DataStore.changedOutside()) {
                DataStore.Data fresh = DataStore.load();
                if (fresh != null) {
                    playerList = fresh.players; waitingQueue = fresh.queue; matchHistory = fresh.history;
                    matchManager = fresh.matches; teams = fresh.teams;
                }
            }
            displayMenu();
            choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    System.out.println("\n--- ALL REGISTERED PLAYERS ---");
                    playerList.displayPlayers();
                    break;

                case 2:
                    int newID = readInt("Enter new player ID: ");
                    if (playerList.searchPlayer(newID) != null) {
                        System.out.println("Player ID already exists!");
                        break;
                    }
                    String newName = readText("Enter player name: ");
                    int startingScore = readNonNegativeInt("Enter starting score: ");
                    playerList.addPlayer(new Player(newID, newName, startingScore));
                    break;

                case 3:
                    int searchID = readInt("Enter player ID to search: ");
                    Player found = playerList.searchPlayer(searchID);
                    if (found == null) System.out.println("Player not found!");
                    else found.displayPlayer();
                    break;

                case 4:
                    int deleteID = readInt("Enter player ID to delete: ");
                    if (playerList.deletePlayer(deleteID)) {
                        waitingQueue.removePlayer(deleteID);
                        System.out.println("Player was also removed from the waiting queue, if present.");
                    }
                    break;

                case 5:
                    int updateID = readInt("Enter player ID: ");
                    if (playerList.searchPlayer(updateID) == null) {
                        System.out.println("Player not found!");
                    } else {
                        int updatedScore = readNonNegativeInt("Enter new score: ");
                        playerList.updatePlayerScore(updateID, updatedScore);
                    }
                    break;

                case 6:
                    int queueID = readInt("Enter player ID to add to waiting queue: ");
                    Player queuePlayer = playerList.searchPlayer(queueID);
                    if (queuePlayer == null) System.out.println("Player not found!");
                    else waitingQueue.enqueue(queuePlayer);
                    break;

                case 7:
                    waitingQueue.dequeue();
                    break;

                case 8:
                    waitingQueue.displayQueue();
                    break;

                case 9:
                    Player nextPlayer = waitingQueue.peek();
                    if (nextPlayer != null) {
                        System.out.println("Next player: " + nextPlayer.getName()
                                + " (ID: " + nextPlayer.getPlayerID() + ")");
                    }
                    break;

                case 10:
                    int id1 = readInt("Enter Player 1 ID: ");
                    int id2 = readInt("Enter Player 2 ID: ");
                    int winnerID = readInt("Enter Winner ID: ");
                    int points = readNonNegativeInt("Enter winning points (must be greater than 0): ");
                    matchManager.completeMatch(id1, id2, winnerID, points);
                    break;

                case 11:
                    matchManager.displayMatchHistory();
                    break;

                case 12:
                    matchManager.undoLastMatch();
                    break;

                case 13:
                    leaderboard.displayLeaderboard(playerList);
                    break;

                case 14:
                    int teamID = readInt("Enter new team ID: ");
                    String teamName = readText("Enter team name: ");
                    teams.createTeam(teamID, teamName);
                    break;

                case 15:
                    int assignTeamID = readInt("Enter team ID: ");
                    int assignPlayerID = readInt("Enter player ID: ");
                    Player member = playerList.searchPlayer(assignPlayerID);
                    if (member == null) System.out.println("Player not found!");
                    else teams.assignPlayer(assignTeamID, member);
                    break;

                case 16:
                    teams.displayAllTeams();
                    break;

                case 0:
                    System.out.println("Exiting Gaming Arcade Manager. Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice! Please select a listed option.");
            }
            // Save after every action so the Swing UI sees the same data.
            DataStore.save(playerList, waitingQueue, matchHistory, matchManager, teams, null);
        } while (choice != 0);

        SCANNER.close();
    }

    private static void displayMenu() {
        System.out.println("\n====================================");
        System.out.println("       GAMING ARCADE MANAGER");
        System.out.println("====================================");
        System.out.println("1. Display all players");
        System.out.println("2. Add a new player");
        System.out.println("3. Search player");
        System.out.println("4. Delete player");
        System.out.println("5. Update player score");
        System.out.println("6. Add player to waiting queue");
        System.out.println("7. Remove next player from queue");
        System.out.println("8. Display waiting queue");
        System.out.println("9. View next waiting player");
        System.out.println("10. Complete a match");
        System.out.println("11. Display match history");
        System.out.println("12. Undo last match");
        System.out.println("13. Display leaderboard");
        System.out.println("14. Create team");
        System.out.println("15. Assign player to team");
        System.out.println("16. Display all teams");
        System.out.println("0. Exit");
        System.out.println("====================================");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static int readNonNegativeInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value >= 0) return value;
            System.out.println("Value cannot be negative.");
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }
}
