public class Player {

    private int playerID;
    private String name;
    private int score;

    public Player(int playerID, String name, int score) {
        this.playerID = playerID;
        this.name = name;
        this.score = score;
    }

    public int getPlayerID() {
        return playerID;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void displayPlayer() {
        System.out.println("Player ID: " + playerID);
        System.out.println("Name: " + name);
        System.out.println("Score: " + score);
    }
}
