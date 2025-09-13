/*
 * Author: Simon Lartey
 * Date: 2025-08-10
 * Project: Mastermind (ASCII7)
 * Description: CLI entrypoint. Boots the database (creates DB + tables if needed),
 *              then runs the main menu loop for gameplay and utilities.
 *
 * How to run:
 *   1) Compile:
 *        javac -cp ".:lib/postgresql-42.7.7.jar" *.java
 *   2) Run:
 *        java -cp ".:lib/postgresql-42.7.7.jar" Main
 */

 import java.util.Scanner;

 public class Main {
     public static void main(String[] args) {
         // Bootstrap database once at startup
         Database.createDatabaseAndStartGame();
         Database.testConnection();
 
         Scanner scanner = new Scanner(System.in);
         boolean keepPlaying = true;   // game will continue until this remains true
 
         while (keepPlaying) {
             View.startMenu();
             System.out.print("\nYour choice: ");
             try {
                 int choice = scanner.nextInt();
                 scanner.nextLine(); // clear the buffer
 
                 switch (choice) {
                     case 1: // Start Game
                         int gameChoice = View.startGame();
                         switch (gameChoice) {
                             case 1: // New Game
                                 Game newGameSession = new Game(); // created now; player filled at end
                                 while (newGameSession.isRunning()) {
                                     newGameSession.playTurn();
                                 }
                                 newGameSession.manageGameSessionState();
                                 break;
 
                             case 2: // Load Game
                                 if (!Database.doesLoadExist()) { // check if a load exists
                                     System.out.println("No saved game available!");
                                     System.out.println("\nPress [Enter] to exit.");
                                     scanner.nextLine();
                                 } else {
                                     int attempts = Database.loadGame(); // returns previous attempt number
                                     Game savedSession = new Game(
                                             attempts,
                                             Database.loadGameStartTime(),
                                             Database.loadGameSessionCode()
                                     );
                                     while (savedSession.isRunning()) {
                                         savedSession.playTurn();
                                     }
                                     savedSession.manageGameSessionState();
                                 }
                                 break;
 
                             default: // same as New Game, but shows 'How to Play' first
                                 View.howToPlay();
                                 Game gameSession = new Game();
                                 while (gameSession.isRunning()) {
                                     gameSession.playTurn();
                                 }
                                 gameSession.manageGameSessionState();
                                 break;
                         }
                         break; // end case 1 (Start Game)
 
                     case 2: // View Leaderboard
                         Database.viewLeaderboardByScore();
                         System.out.println("\nPress [Enter] to exit.");
                         scanner.nextLine();
                         break;
 
                     case 3: // How to play?
                         View.howToPlay();
                         System.out.print("\n[Enter] to Continue");
                         scanner.nextLine();
                         break;
 
                     case 4: // Reset all data!
                         System.out.println("""
                                 
                                          ┏┓                                              ┳┓┏┓┏┓┏┓┏┳┓  ┏┓┓ ┓   ┳┓┏┓┏┳┓┏┓╻╻╻
                                          ┣┫┏┓┏┓  ┓┏┏┓┓┏  ┏┓┏┏┓┏┓  ┓┏┏┓┓┏  ┓┏┏┏┓┏┓╋  ╋┏┓  ┣┫┣ ┗┓┣  ┃   ┣┫┃ ┃   ┃┃┣┫ ┃ ┣┫┃┃┃
                                          ┛┗┛ ┗   ┗┫┗┛┗┻  ┛┗┻┛ ┗   ┗┫┗┛┗┻  ┗┻┛┗┻┛┗┗  ┗┗┛  ┛┗┗┛┗┛┗┛ ┻   ┛┗┗┛┗┛  ┻┛┛┗ ┻ ┛┗•••
                                                   ┛                ┛
                                 """);
                         System.out.print("(1)Yes or (2)No: ");
                         int confirm = scanner.nextInt();
                         scanner.nextLine(); // buffer
                         if (confirm == 1) {
                             // TRUNCATE multiple tables at once; RESTART IDENTITY resets sequences
                             Database.clearTable("game_states, game_sessions, players");
                             System.out.print("Reset Complete.");
                             System.out.println("\nPress [Enter] to continue.");
                             scanner.nextLine();
                         }
                         break;
 
                     case 5: // Exit Game
                         keepPlaying = false;
                         break;
 
                     default:
                         System.out.println("Invalid option. Try again.");
                         break;
                 }
             } catch (java.util.InputMismatchException e) {
                 System.out.println("Invalid input. Please enter a valid number.");
                 scanner.nextLine(); // Clear the invalid input
             }
         }
 
         System.out.println("""
                 
                 
                             ┏┳┓┓     ┓    ┏        ┓    •    ╻
                              ┃ ┣┓┏┓┏┓┃┏┏  ╋┏┓┏┓  ┏┓┃┏┓┓┏┓┏┓┏┓┃
                              ┻ ┛┗┗┻┛┗┛┗┛  ┛┗┛┛   ┣┛┗┗┻┗┫┗┛┗┗┫•
                                                  ┛     ┛    ┛
                 """);
 
         scanner.close();
     }
 }
 