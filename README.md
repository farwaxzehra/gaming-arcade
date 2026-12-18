# 🎮 Gaming Arcade Manager

A Java-based Gaming Arcade Management System built using **Object-Oriented Programming, Data Structures, Algorithms, and Java Swing**. It provides both GUI and console interfaces to manage players, queues, teams, matches, scores, and leaderboards.

<img width="483" height="217" alt="image" src="https://github.com/user-attachments/assets/01f65a50-5662-46e6-a984-3e84f9696630" />

<img width="617" height="299" alt="image" src="https://github.com/user-attachments/assets/860d6a91-26c0-4623-b558-6f31d8d28624" />


## ✨ Features

- **Player Management:** Add, view, update, and delete players.
- **Queue Management:** Manage waiting players using a Circular Queue (FIFO).
- **Match Management:** Record matches, update scores, and undo the latest match.
- **Team Management:** Create teams and assign players.
- **Leaderboard:** Rank players using Bubble Sort.
- **Match History:** Maintain match records using a Stack.
- **GUI:** Interactive Java Swing interface.
- **Data Persistence:** Save and load application data.
- **Synchronization:** Share data between GUI and console interfaces.

## 🛠️ Technologies Used

- Java
- Java Swing & AWT
- Object-Oriented Programming (OOP)
- File Handling
- Data Structures & Algorithms

## 🧠 Data Structures & Algorithms

| Concept        | Implementation       |
| -------------- | -------------------- |
| Linked List    | Player Management    |
| Circular Queue | Waiting Queue        |
| Stack          | Match History & Undo |
| Arrays         | Team Management      |
| Bubble Sort    | Leaderboard Ranking  |

## 🚀 How to Run

**1. Compile the project:**

```bash
javac *.java
```

**2. Run the GUI application:**

```bash
java ArcadeUI
```

**3. Run the Console application:**

```bash
java Main
```

**Requirements:** JDK installed and configured.

## 💾 Data Storage

Application data is managed through `ArcadeData.java` and stored locally in `data/arcade.dat`. Player records, queues, teams, and match history are saved and loaded automatically.

## 📁 Project Structure

```text
Gaming-Arcade-Manager/
├── ArcadeUI.java
├── ArcadeData.java
├── Main.java
├── Player.java
├── Playerlinkedlist.java
├── CircularQueue.java
├── Match.java
├── MatchManager.java
├── MatchStack.java
├── Leaderboard.java
├── team.java
├── teammanager.java
├── avatars/
├── data/
└── README.md
```

## 🎯 Project Objective

To demonstrate the practical implementation of **Data Structures, Algorithms, OOP concepts, GUI development, and file handling** through a functional gaming arcade management application.

---

**Academic Project | Java | Data Structures & Algorithms By Syeda Farwa & Alishba Khan**
