import java.util.Scanner;

public class Player {
    java.util.Scanner scanner = new java.util.Scanner(System.in);
    private String username;
    private String email;

    public Player() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    // Validates if the email is valid or not, and asks the player to enter until its correct
    public void setEmail(String email) {
        if (email.contains("@") && email.contains(".") && email.indexOf("@") < email.lastIndexOf(".")) {
            this.email = email;
        } else {
            throw new IllegalArgumentException("Invalid email address. Please try again.");
        }
    }

    public void addPlayer(){
        System.out.print("\nEnter your username: ");
        setUsername(scanner.nextLine());
        while (true) { // I'm not sure of better way than while (true)
            System.out.print("Enter your email to save your progress: ");
            try {
                setEmail(scanner.nextLine()); // Pass to setter to validate
                if (!checkPlayer(this.username, this.email)) { // If the player does not exist in a database, then add the player
                    Database.addPlayer(this.username, this.email);
                }
                break; // Exit the loop if the email is valid
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // Method to check if a player already exists in a database
    public boolean checkPlayer(String username, String email) {
        return Database.doesPlayerExist(username, email);
    }
}