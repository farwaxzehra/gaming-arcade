// Manages teams using a manually managed array (no ArrayList).
public class teammanager {
    private team[] teams;
    private int teamCount;

    public teammanager() {
        teams = new team[5];
        teamCount = 0;
    }

    public void createTeam(int teamID, String teamName) {
        if (teamName == null || teamName.trim().isEmpty()) {
            System.out.println("Team name cannot be empty!");
            return;
        }
        if (searchTeam(teamID) != null) {
            System.out.println("Team ID already exists!");
            return;
        }
        if (teamCount == teams.length) {
            team[] larger = new team[teams.length * 2];
            for (int i = 0; i < teams.length; i++) larger[i] = teams[i];
            teams = larger;
        }
        teams[teamCount++] = new team(teamID, teamName);
        System.out.println("Team created successfully!");
    }

    public team searchTeam(int teamID) {
        for (int i = 0; i < teamCount; i++) {
            if (teams[i].getTeamID() == teamID) return teams[i];
        }
        return null;
    }

    public void assignPlayer(int teamID, Player player) {
        team selectedTeam = searchTeam(teamID);
        if (selectedTeam == null) {
            System.out.println("Team not found!");
            return;
        }
        if (player == null) {
            System.out.println("Player not found!");
            return;
        }
        selectedTeam.addPlayer(player);
    }

    public void displayAllTeams() {
        if (teamCount == 0) {
            System.out.println("No teams available!");
            return;
        }
        for (int i = 0; i < teamCount; i++) {
            System.out.println("\n-------------------");
            teams[i].displayTeam();
        }
    }
}
