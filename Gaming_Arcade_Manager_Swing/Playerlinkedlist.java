// Singly Linked List for managing registered players.
public class Playerlinkedlist {
    private class Node {
        Player data;
        Node next;
        Node(Player data) { this.data = data; }
    }

    private Node head;
    private int size;

    public Playerlinkedlist() {
        head = null;
        size = 0;
    }

    public int getSize() { return size; }

    public void addPlayer(Player player) {
        if (player == null) {
            System.out.println("Invalid player!");
            return;
        }
        if (searchPlayer(player.getPlayerID()) != null) {
            System.out.println("Player ID already exists!");
            return;
        }

        Node newNode = new Node(player);
        if (head == null) {
            head = newNode;
        } else {
            Node current = head;
            while (current.next != null) current = current.next;
            current.next = newNode;
        }
        size++;
        System.out.println("Player added successfully!");
    }

    public Player searchPlayer(int id) {
        Node current = head;
        while (current != null) {
            if (current.data.getPlayerID() == id) return current.data;
            current = current.next;
        }
        return null;
    }

    public Player searchPlayer(String name) {
        if (name == null) return null;
        Node current = head;
        while (current != null) {
            if (current.data.getName().equalsIgnoreCase(name)) return current.data;
            current = current.next;
        }
        return null;
    }

    public boolean deletePlayer(int id) {
        if (head == null) {
            System.out.println("No players available!");
            return false;
        }
        if (head.data.getPlayerID() == id) {
            head = head.next;
            size--;
            System.out.println("Player deleted successfully!");
            return true;
        }

        Node current = head;
        while (current.next != null) {
            if (current.next.data.getPlayerID() == id) {
                current.next = current.next.next;
                size--;
                System.out.println("Player deleted successfully!");
                return true;
            }
            current = current.next;
        }
        System.out.println("Player not found!");
        return false;
    }

    public void updatePlayerScore(int id, int newScore) {
        Player player = searchPlayer(id);
        if (player == null) {
            System.out.println("Player not found!");
            return;
        }
        if (newScore < 0) {
            System.out.println("Score cannot be negative!");
            return;
        }
        player.setScore(newScore);
        System.out.println("Score updated successfully!");
    }

    public void displayPlayers() {
        if (head == null) {
            System.out.println("No players registered!");
            return;
        }
        Node current = head;
        while (current != null) {
            current.data.displayPlayer();
            System.out.println("-------------------");
            current = current.next;
        }
    }

    // Returns a new array containing the same Player objects.
    // Sorting this array will not change the linked-list order.
    public Player[] getPlayersArray() {
        Player[] players = new Player[size];
        Node current = head;
        int index = 0;
        while (current != null) {
            players[index++] = current.data;
            current = current.next;
        }
        return players;
    }
}
