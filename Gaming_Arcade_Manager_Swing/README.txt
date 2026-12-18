GAMING ARCADE MANAGER - FIXED SOURCE FILES

Files included:
- Main.java
- Playerlinkedlist.java
- CircularQueue.java
- MatchManager.java
- team.java
- teammanager.java
- Player.java
- Match.java
- MatchStack.java
- Leaderboard.java

Requirements:
- Java JDK installed
- All .java files kept in the same folder (no package declarations)

Compile:
    javac *.java

Run:
    java Main

Notes:
- The project uses one Playerlinkedlist as the source of truth for registered players.
- The waiting queue prevents duplicate player entries.
- Team and teammanager use manually managed arrays instead of ArrayList.
- Main includes player, queue, match, leaderboard, and team menu operations.
- Ten sample players are loaded when the program starts: five boys and five girls.
- The Swing avatar folder contains five boy portraits and five girl portraits; Ali keeps his own 101.png avatar.

SHARED DATA FILE (UI <-> CODE LINK)
- DataStore.java saves everything to one file: arcade_data.txt (players, scores, waiting queue, teams, match history).
- ArcadeUI (Swing) and Main (console menu) both load this file when they start and save it after every change.
  Example: change Ayesha's score to 70 in the UI -> Main shows 70; change it in Main -> the UI shows it.
- If the UI is open and Main changes the file (or the other way round), the UI reloads by itself within about 1 second.
  Main loads the newest data before showing its menu each time.
- The first time you run either program the file is created from the sample players. To start again with the
  sample players, close both programs and delete arcade_data.txt.
- Run both from this project folder so they use the same arcade_data.txt.
- Changed files: Main.java (loads/saves the data file) and ArcadeUI.java. New file: DataStore.java.
  The numbers written inside Main.java / ArcadeUI.java for the sample players are only the first-time defaults.
