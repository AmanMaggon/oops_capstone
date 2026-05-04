import java.util.Scanner;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class VulnerableApp {

    // Hardcoded password vulnerability
    private static final String DB_PASSWORD = "super_secret_password_123";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.print("Enter username to search: ");
        
        // SOURCE: user input entering the program
        String userInput = scanner.nextLine();

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/test", "root", DB_PASSWORD);
            Statement stmt = conn.createStatement();
            
            // SINK: Unsafe execution (SQL Injection)
            String query = "SELECT * FROM users WHERE username = '" + userInput + "'";
            stmt.executeQuery(query);
            
            // SINK: Unsafe execution (Command Injection)
            Runtime.getRuntime().exec("ping " + userInput);

            // Println usage vulnerability
            System.out.println("Search completed for: " + userInput);

        } catch (Exception e) {
            // Empty catch block vulnerability
        }
    }
}
