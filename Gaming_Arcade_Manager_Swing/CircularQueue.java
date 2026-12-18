// Array-based Circular Queue for waiting players (FIFO).
public class CircularQueue {
    private Player[] queue;
    private int front;
    private int rear;
    private int size;
    private int capacity;

    public CircularQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Queue capacity must be positive.");
        this.capacity = capacity;
        queue = new Player[capacity];
        front = 0;
        rear = -1;
        size = 0;
    }

    public boolean isEmpty() { return size == 0; }
    public boolean isFull() { return size == capacity; }
    public int getSize() { return size; }

    public boolean containsPlayer(int playerID) {
        for (int i = 0; i < size; i++) {
            int index = (front + i) % capacity;
            if (queue[index].getPlayerID() == playerID) return true;
        }
        return false;
    }

    public void enqueue(Player player) {
        if (player == null) {
            System.out.println("Invalid player!");
            return;
        }
        if (containsPlayer(player.getPlayerID())) {
            System.out.println("This player is already in the waiting queue!");
            return;
        }
        if (isFull()) {
            System.out.println("Waiting queue is full!");
            return;
        }

        rear = (rear + 1) % capacity;
        queue[rear] = player;
        size++;
        System.out.println(player.getName() + " added to waiting queue.");
    }

    public Player dequeue() {
        if (isEmpty()) {
            System.out.println("Waiting queue is empty!");
            return null;
        }
        Player removedPlayer = queue[front];
        queue[front] = null;
        front = (front + 1) % capacity;
        size--;
        if (size == 0) {
            front = 0;
            rear = -1;
        }
        System.out.println(removedPlayer.getName() + " removed from waiting queue.");
        return removedPlayer;
    }

    // Removes a specific player while preserving the FIFO order of others.
    public boolean removePlayer(int playerID) {
        if (isEmpty()) return false;
        Player[] remaining = new Player[capacity];
        int count = 0;
        boolean removed = false;

        for (int i = 0; i < size; i++) {
            Player current = queue[(front + i) % capacity];
            if (current.getPlayerID() == playerID) {
                removed = true;
            } else {
                remaining[count++] = current;
            }
        }

        if (removed) {
            queue = remaining;
            front = 0;
            size = count;
            rear = size - 1;
        }
        return removed;
    }

    public Player peek() {
        if (isEmpty()) {
            System.out.println("Queue is empty!");
            return null;
        }
        return queue[front];
    }

    public void displayQueue() {
        if (isEmpty()) {
            System.out.println("No players waiting!");
            return;
        }
        System.out.println("\n===== WAITING PLAYERS =====");
        for (int i = 0; i < size; i++) {
            Player player = queue[(front + i) % capacity];
            System.out.println((i + 1) + ". " + player.getName()
                    + " (ID: " + player.getPlayerID() + ")");
        }
    }
}
