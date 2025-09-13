/*
 * Author: Simon Lartey
 * Date: 2025-08-10
 * Project: Mastermind (ASCII7) – Database layer
 * Description: Handles PostgreSQL connectivity, database bootstrap (create DB + tables),
 *              and all CRUD used by the game. Includes null-guards, admin connection for
 *              DB creation, and input validation for saving game state.
 *
 * How to run: Ensure PostgreSQL is running locally. Compile with the JDBC jar on the classpath:
 *   javac -cp ".:lib/postgresql-42.7.7.jar" *.java
 *   java  -cp ".:lib/postgresql-42.7.7.jar" Main
 */

 import java.sql.*;
 import java.time.LocalDateTime;
 import java.util.ArrayList;
 import java.util.List;
 
 public class Database {
 
     private static final String URL = "jdbc:postgresql://localhost:5432/";  // base URL
     private static final String USER = "simon";      // use your actual local role
     private static final String PASSWORD = "";       // set if your setup requires one
     private static final String DB_NAME = "ascii7";
 
     private static Connection connection;
 
     /** Connect to the game database (ascii7) */
     public static Connection getConnection() {
         try {
             if (connection == null || connection.isClosed()) {
                 connection = DriverManager.getConnection(URL + DB_NAME, USER, PASSWORD);
             }
         } catch (SQLException e) {
             System.err.println("Error establishing database connection: " + e.getMessage());
             return null;
         }
         return connection;
     }
 
     /** Connect to a maintenance DB (postgres) to check/create ascii7 */
     private static Connection getAdminConnection() throws SQLException {
         return DriverManager.getConnection(URL + "postgres", USER, PASSWORD);
     }
 
     public static void closeConnection() {
         if (connection != null) {
             try {
                 connection.close();
                 System.out.println("Database connection closed.");
             } catch (SQLException e) {
                 System.out.println("Error closing database connection: " + e.getMessage());
             }
         }
     }
 
     // Method to test connection
     public static void testConnection() {
         try (Connection connection = getConnection()) {
             if (connection != null) {
                 System.out.println("Connected to the database successfully!\n");
             } else {
                 System.err.println("Failed to connect to the database.\n");
             }
         } catch (SQLException e) {
             System.err.println("Failed to connect to the database: " + e.getMessage());
         }
     }
 
     /** Ensure DB exists, then ensure tables exist */
     public static void createDatabaseAndStartGame() {
         // 1) Ensure the database exists using the admin connection
         try (Connection admin = getAdminConnection()) {
             if (!doesDatabaseExist(admin)) {
                 createDatabase(admin);
             }
         } catch (SQLException e) {
             System.err.println("Error while connecting or creating database: " + e.getMessage());
             return; // bail out—no DB to work with
         }
 
         // 2) Now connect to the actual game DB and ensure tables exist
         try (Connection db = getConnection()) {
             if (db == null) {
                 System.err.println("Cannot create tables: database connection is null.");
                 return;
             }
             createTables(db);
         } catch (SQLException e) {
             System.err.println("Error ensuring tables exist: " + e.getMessage());
         }
     }
 
     // Method to check if the database already exists
     private static boolean doesDatabaseExist(Connection connection) {
         if (connection == null) return false;
         String query = "SELECT 1 FROM pg_database WHERE datname = '" + DB_NAME + "'";
         try (Statement stmt = connection.createStatement();
              ResultSet rs = stmt.executeQuery(query)) {
             return rs.next();  // true if the database exists
         } catch (SQLException e) {
             return false;
         }
     }
 
     // Method to create the database if it doesn't exist
     private static void createDatabase(Connection connection) {
         if (connection == null) return;
         try (Statement stmt = connection.createStatement()) {
             String createDatabaseQuery = "CREATE DATABASE " + DB_NAME;
             stmt.executeUpdate(createDatabaseQuery);
             System.out.println("Database created: " + DB_NAME);
         } catch (SQLException e) {
             System.err.println("Error creating database: " + e.getMessage());
         }
     }
 
     /** Create tables — executed as separate DDL statements */
     public static void createTables(Connection connection) {
         if (connection == null) {
             System.err.println("createTables: connection is null");
             return;
         }
 
         String players =
             "CREATE TABLE IF NOT EXISTS players (" +
             "  player_id INTEGER GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_players_id PRIMARY KEY, " +
             "  username VARCHAR(20) NOT NULL, " +
             "  email VARCHAR(50) CONSTRAINT check_email_format CHECK (email LIKE '%@%' AND email LIKE '%.com')" +
             ");";
 
         String sessions =
             "CREATE TABLE IF NOT EXISTS game_sessions (" +
             "  game_session_id INTEGER GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_gameSession_id PRIMARY KEY, " +
             "  player_id INTEGER CONSTRAINT fk_game_session_player_id REFERENCES players (player_id), " +
             "  start_time TIMESTAMP NOT NULL, " +
             "  end_time TIMESTAMP, " +
             "  code_to_guess VARCHAR(50) NOT NULL, " +
             "  player_win_attempt NUMERIC(1), " +
             "  final_score NUMERIC(5), " +
             "  result BOOLEAN" +
             ");";
 
         // Increase color size to avoid errors when something unexpected sneaks in
         String states =
             "CREATE TABLE IF NOT EXISTS game_states (" +
             "  game_session_id INTEGER CONSTRAINT fk_game_state_gameSession_id " +
             "    REFERENCES game_sessions (game_session_id) ON DELETE CASCADE, " +
             "  cell_id INTEGER GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_cell_id PRIMARY KEY, " +
             "  color VARCHAR(16), " +
             "  correct_colors NUMERIC(1), " +
             "  correct_positions NUMERIC(1)" +
             ");";
 
         try (Statement st = connection.createStatement()) {
             st.executeUpdate(players);
             st.executeUpdate(sessions);
             st.executeUpdate(states);
         } catch (SQLException e) {
             System.err.println("Error creating table(s): " + e.getMessage());
         }
     }
 
     // Method to truncate the table without dropping it
     public static void clearTable(String table){
         String query = "TRUNCATE TABLE " + table + " RESTART IDENTITY;";
         try (Connection connection = getConnection()) {
             if (connection == null) { System.err.println("DB not available"); return; }
             try (Statement statement = connection.createStatement()) {
                 statement.executeUpdate(query);
             }
         } catch (SQLException e) {
             System.err.println("Error clearing table '" + table + "': " + e.getMessage());
         }
     }
 
     // Method to check if a player exists
     public static boolean doesPlayerExist(String playerName, String email) {
         String query = "SELECT COUNT(*) FROM players WHERE username = '"+playerName+"' AND email = '"+email+"';";
         try (Connection connection = getConnection()) {
             if (connection == null) return false;
             try (Statement statement = connection.createStatement();
                  ResultSet rs = statement.executeQuery(query)) {
                 if (rs.next()) {
                     return rs.getInt(1) == 1;
                 }
             }
         } catch (SQLException e) {
             e.printStackTrace();
         }
         return false;
     }
 
     // Method to add player
     public static void addPlayer(String username, String email) {
         String query = "INSERT INTO players (username,email) VALUES ('"+username+"','"+email+"')";
         try (Connection connection = getConnection()) {
             if (connection == null) { System.err.println("DB not available"); return; }
             try (Statement statement = connection.createStatement()) {
                 statement.executeUpdate(query);
             }
         } catch (SQLException e) {
             System.err.println("Error adding player: " + e.getMessage());
         }
     }
 
     // Method to list all players
     public static void getAllPlayers() {
         String query = "SELECT username, email FROM players";
         try (Connection connection = getConnection()) {
             if (connection == null) { System.err.println("DB not available"); return; }
             try (Statement statement = connection.createStatement();
                  ResultSet resultSet = statement.executeQuery(query)) {
 
                 System.out.println("\nList of Players:");
                 System.out.printf("%-20s %-30s%n", "Username", "Email");
 
                 while (resultSet.next()) {
                     String username = resultSet.getString("username");
                     String email = resultSet.getString("email");
                     System.out.printf("%-20s %-30s%n", username, email);
                 }
             }
         } catch (SQLException e) {
             System.err.println("Error fetching players: " + e.getMessage());
         }
     }
 
     // Method to store the initial game session
     public static void storeGameSession(List<String> code_to_guess, LocalDateTime startTime) {
         String startTimeFormatted = startTime.toString();
         String query = "INSERT INTO game_sessions (code_to_guess, start_time) " +
                        "VALUES ('"+String.join(",", code_to_guess)+"', '"+startTimeFormatted+"');";
         try (Connection connection = getConnection()) {
             if (connection == null) { System.err.println("DB not available"); return; }
             try (Statement statement = connection.createStatement()) {
                 statement.executeUpdate(query);
             }
         } catch (SQLException e) {
             System.err.println("Error adding session: " + e.getMessage());
         }
     }
 
     // Method to store the final game details after the game ends
     public static void updateGameSession(String username,String email, boolean result, ArrayList<String> codeToGuess,int attempt, int finalScore, LocalDateTime startTime, LocalDateTime endTime) {
         String startTimeFormatted = startTime.toString();
         String endTimeFormatted = endTime.toString();
 
         String query = "UPDATE game_sessions " +
                 "SET player_id = (SELECT player_id FROM players WHERE username = '"+username+"' AND email ='"+email+"' ), " +
                 "    end_time = '"+endTimeFormatted+"', " +
                 "    code_to_guess = '"+String.join(",", codeToGuess)+"', " +
                 "    player_win_attempt = '"+attempt+"',  " +
                 "    result = '"+result+"', " +
                 "    final_score = '"+finalScore+"' " +
                 "WHERE start_time = '"+startTimeFormatted+"' " +
                 "  AND game_session_id = (SELECT game_session_id " +
                 "                         FROM game_sessions " +
                 "                         WHERE player_id IS NULL " +
                 "                         ORDER BY game_session_id DESC " +
                 "                         FETCH FIRST 1 ROW ONLY);";
         try (Connection connection = getConnection()) {
             if (connection == null) { System.err.println("DB not available"); return; }
             try (Statement statement = connection.createStatement()) {
                 statement.executeUpdate(query);
             }
         } catch (SQLException e) {
             System.err.println("Error adding session: " + e.getMessage());
         }
     }
 
     // Method to view leaderboard by wins
     public static void viewLeaderboardByWins(){
         String query = "SELECT p.username, COUNT(gs.result) AS wins " +
                 "FROM game_sessions gs " +
                 "JOIN players p ON (p.player_id = gs.player_id) " +
                 "WHERE gs.result = TRUE " +
                 "GROUP BY p.player_id " +
                 "ORDER BY wins DESC " +
                 "FETCH FIRST 5 ROWS ONLY;";
         try (Connection connection = getConnection()) {
             if (connection == null) { System.err.println("DB not available"); return; }
             try (Statement statement = connection.createStatement();
                  ResultSet resultSet = statement.executeQuery(query)) {
 
                 System.out.println("\n\t\t  Leaderboard:");
                 int rank = 1;
 
                 while (resultSet.next()) {
                     String username = resultSet.getString("username");
                     int wins = resultSet.getInt("wins");
                     System.out.printf("%d. %-20s Wins: %d\n", rank++, username, wins);
                 }
             }
         } catch (SQLException e) {
             System.err.println("Error retrieving leaderboard: " + e.getMessage());
         }
     }
 
     // Method to view leaderboard by score
     public static void viewLeaderboardByScore(){
         String query = "SELECT p.username, SUM(gs.final_score) AS total_score " +
                 "FROM game_sessions gs " +
                 "JOIN players p ON (p.player_id = gs.player_id) " +
                 "GROUP BY p.player_id, p.username " +
                 "ORDER BY total_score DESC " +
                 "FETCH FIRST 5 ROWS ONLY";
 
         try (Connection connection = getConnection()) {
             if (connection == null) { System.err.println("DB not available"); return; }
             try (Statement statement = connection.createStatement();
                  ResultSet resultSet = statement.executeQuery(query)) {
 
                 System.out.println("""
                                     
                                     
                                     ┓ ┏┓┏┓┳┓┏┓┳┓┳┓┏┓┏┓┳┓┳┓
                                     ┃ ┣ ┣┫┃┃┣ ┣┫┣┫┃┃┣┫┣┫┃┃
                                     ┗┛┗┛┛┗┻┛┗┛┛┗┻┛┗┛┛┗┛┗┻┛
                                     
                                     """);
                 int rank = 1;
 
                 while (resultSet.next()) {
                     String username = resultSet.getString("username");
                     int totalScore = resultSet.getInt("total_score");
                     System.out.printf("%10d. %-20s Score: %d\n", rank++, username, totalScore);
                 }
             }
         } catch (SQLException e) {
             System.err.println("Error retrieving leaderboard: " + e.getMessage());
         }
     }
 
     // Method to check if a load state exists
     public static boolean doesLoadExist() {
         String query = "SELECT game_session_id FROM game_sessions " +
                        "WHERE player_id IS NULL " +
                        "ORDER BY game_session_id DESC FETCH FIRST 1 ROW ONLY;";
         try (Connection connection = getConnection()) {
             if (connection == null) return false;
             try (Statement statement = connection.createStatement();
                  ResultSet rs = statement.executeQuery(query)) {
                 return rs.next();
             }
         } catch (SQLException e) {
             e.printStackTrace();
             return false;
         }
     }
 
     // Method to load the saved game session code
     public static ArrayList<String> loadGameSessionCode(){
         ArrayList<String> codeToGuess = null;
         String query = "SELECT code_to_guess " +
                        "FROM game_sessions " +
                        "ORDER BY game_session_id DESC " +
                        "FETCH FIRST 1 ROW ONLY;";
         try (Connection connection = getConnection()) {
             if (connection == null) return new ArrayList<>();
             try (Statement statement = connection.createStatement();
                  ResultSet resultSet = statement.executeQuery(query)) {
 
                 if (resultSet.next()) {
                     String codeString = resultSet.getString("code_to_guess");
                     codeToGuess = new ArrayList<>(List.of(codeString.split(",")));
                 } else {
                     System.err.println("No game session found! Returning an empty list.");
                     codeToGuess = new ArrayList<>();
                 }
             }
         } catch (SQLException e) {
             System.err.println("Error retrieving game session: " + e.getMessage());
             return new ArrayList<>();
         }
         return codeToGuess;
     }
 
     // Method to load the saved start time
     public static LocalDateTime loadGameStartTime() {
         String query = "SELECT start_time FROM game_sessions ORDER BY game_session_id DESC FETCH FIRST 1 ROW ONLY;";
         try (Connection connection = getConnection()) {
             if (connection == null) return null;
             try (Statement statement = connection.createStatement();
                  ResultSet resultSet = statement.executeQuery(query)) {
 
                 if (resultSet.next()) {
                     return resultSet.getTimestamp("start_time").toLocalDateTime();
                 }
             }
         } catch (SQLException e) {
             System.err.println("Error retrieving game session: " + e.getMessage());
         }
         return null;
     }
 
     // Method to load the game
     public static int loadGame(){
         int attempts = 0; // Needed to start from the last attempt
         ArrayList<String> guess = new ArrayList<>();
         int guessIndex = 0;
         Board board = new Board();
         String query = "SELECT * FROM game_states ORDER BY cell_id;";
         try (Connection connection = getConnection()) {
             if (connection == null) return 0;
             try (Statement statement = connection.createStatement();
                  ResultSet resultSet = statement.executeQuery(query)) {
                 System.out.println("\n\t\t\t    Guesses\t  :    Hints");
                 while (resultSet.next()){
                     attempts = resultSet.getInt("cell_id");
                     String color = resultSet.getString("color");
                     int correctColors = resultSet.getInt("correct_colors");
                     int correctPositions = resultSet.getInt("correct_positions");
                     guess.add(guessIndex, color);
                     guessIndex++;
                     if (guess.size() % CodeMaker.CODE_LENGTH == 0){
                         board.updateBoard(guess, correctColors, correctPositions);
                         System.out.printf("Attempt %d/%d: ", attempts / 4, CodeMaker.MAX_ATTEMPTS);
                         board.viewBoard(correctColors);
                         System.out.println();
                         guess.clear();
                         guessIndex = 0;
                     }
                 }
             }
         } catch (SQLException e) {
             System.out.println("An error occurred while loading the game! " + e.getMessage());
         }
         return attempts / CodeMaker.CODE_LENGTH;
     }
 
     // Method to save the current state after each guess
     public static void saveCurrentState(String color, int correct_colors, int correct_positions){
        if (color == null) return;
    
        // Normalize: accept either one-letter codes or full names
        String token = color.trim().toUpperCase();
    
        String c;
        switch (token) {
            case "R": case "RED":        c = "R"; break;
            case "G": case "GREEN":      c = "G"; break;
            case "B": case "BLUE":       c = "B"; break;
            case "Y": case "YELLOW":     c = "Y"; break;
            case "O": case "ORANGE":     c = "O"; break;
            case "P": case "PURPLE":     c = "P"; break;
            default:
                // Unknown token; don't write junk to DB
                // (You can comment this out if you don’t want logs.)
                System.err.println("Skipping invalid color value: " + color);
                return;
        }
    
        String query =
            "INSERT INTO game_states (game_session_id, color, correct_colors, correct_positions) " +
            "SELECT game_session_id, '" + c + "', '" + correct_colors + "', '" + correct_positions + "' " +
            "FROM game_sessions WHERE player_id IS NULL " +
            "ORDER BY game_session_id DESC FETCH FIRST 1 ROW ONLY;";
    
        try (Connection connection = getConnection()) {
            if (connection == null) { System.err.println("DB not available"); return; }
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(query);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
    
     // Method to delete the last game session
     public static void deleteLastSession() {
         String query = "DELETE FROM game_sessions " +
                 "WHERE game_session_id = (SELECT MAX(game_session_id) FROM game_sessions);";
         try (Connection connection = getConnection()) {
             if (connection == null) { System.err.println("DB not available"); return; }
             try (Statement statement = connection.createStatement()) {
                 statement.executeUpdate(query);
                 System.out.println("Last game session deleted successfully.");
             }
         } catch (SQLException e) {
             System.err.println("Error deleting last session: " + e.getMessage());
         }
     }
 }
 