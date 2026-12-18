// Array-Based Stack for Match History

public class MatchStack {

    // Array to store completed matches
    private Match[] stack;

    // Points to the top match
    private int top;

    // Maximum stack capacity
    private int capacity;

    // CONSTRUCTOR
    public MatchStack(int capacity) {

        this.capacity = capacity;

        stack = new Match[capacity];

        // -1 means stack is empty
        top = -1;
    }

    // CHECK WHETHER STACK IS EMPTY
    public boolean isEmpty() {

        return top == -1;
    }

    // CHECK WHETHER STACK IS FULL
    public boolean isFull() {

        return top == capacity - 1;
    }

    // PUSH: ADD A MATCH TO STACK
    public boolean push(Match match) {

        if (isFull()) {

            System.out.println("Match history is full!");

            return false;
        }

        if (match == null) {

            System.out.println("Invalid match!");

            return false;
        }

        // Increase top and insert match
        stack[++top] = match;

        System.out.println("Match saved in history.");

        return true;
    }

    // POP: REMOVE AND RETURN LATEST MATCH
    public Match pop() {

        if (isEmpty()) {

            System.out.println("No match available to undo!");

            return null;
        }

        // Retrieve latest match
        Match removedMatch = stack[top];

        // Clear old position and decrease top
        stack[top] = null;

        top--;

        return removedMatch;
    }

    // PEEK: VIEW LATEST MATCH
    public Match peek() {

        if (isEmpty()) {

            System.out.println("Match history is empty!");

            return null;
        }

        return stack[top];
    }

    // DISPLAY MATCH HISTORY
    public void displayHistory() {

        if (isEmpty()) {

            System.out.println("No match history available!");

            return;
        }

        System.out.println("\n===== MATCH HISTORY =====");

        // Display from newest to oldest
        for (int i = top; i >= 0; i--) {

            stack[i].displayMatch();

            System.out.println("-------------------");
        }
    }
}