// Team class using a manually managed array (no ArrayList).
public class team {
    private int teamID;
    private String teamName;
    private Player[] players;
    private int playerCount;

    public team(int teamID, String teamName) {
        if (teamName == null || teamName.trim().isEmpty()) {
            throw new IllegalArgumentException("Team name cannot be empty.");
        }
        this.teamID = teamID;
        this.teamName = teamName.trim();
        players = new Player[4];
        playerCount = 0;
    }

    public int getTeamID() { return teamID; }
    public String getTeamName() { return teamName; }

    public boolean containsPlayer(int playerID) {
        for (int i = 0; i < playerCount; i++) {
            if (players[i].getPlayerID() == playerID) return true;
        }
        return false;
    }

    public void addPlayer(Player player) {
        if (player == null) {
            System.out.println("Invalid player!");
            return;
        }
        if (containsPlayer(player.getPlayerID())) {
            System.out.println("Player is already in this team!");
            return;
        }
        if (playerCount == players.length) {
            Player[] larger = new Player[players.length * 2];
            for (int i = 0; i < players.length; i++) larger[i] = players[i];
            players = larger;
        }
        players[playerCount++] = player;
        System.out.println("Player added to team successfully!");
    }

    public void displayTeam() {
        System.out.println("Team ID: " + teamID);
        System.out.println("Team Name: " + teamName);
        System.out.println("Team Members:");
        if (playerCount == 0) {
            System.out.println("No players assigned!");
            return;
        }
        for (int i = 0; i < playerCount; i++) {
            players[i].displayPlayer();
            System.out.println("----------------");
        }
    }
}
