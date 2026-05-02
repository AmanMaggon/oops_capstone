import java.sql.Connection;
import java.sql.Statement;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;

public class VulnerableApp {

    // Regex rule: hardcoded password
    private static final String dbPass = "super_secret_123";

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        // Safe case: using nextInt for purely math, not passed to sink
        System.out.println("Enter age:");
        int age = scanner.nextInt();
        int nextYear = age + 1;
        System.out.println("Next year you will be: " + nextYear);

        // Vulnerable case 1: SQL Injection (Source-Sink)
        System.out.println("Enter username to search:");
        String userInput = scanner.nextLine(); // Source
        String query = "SELECT * FROM users WHERE name = '" + userInput + "'"; // Taint propagation
        
        Connection conn = null; // Assume connection is acquired
        if (conn != null) {
            Statement stmt = conn.createStatement();
            stmt.executeQuery(query); // Sink (CRITICAL)
        }

        // Safe case 2: SQL with constant string (No taint)
        if (conn != null) {
            Statement stmt = conn.createStatement();
            stmt.executeQuery("SELECT * FROM users WHERE active = 1"); // Safe (Constant)
        }

        // Vulnerable case 2: Command Injection
        System.out.println("Enter ping target:");
        String target = scanner.nextLine();
        Runtime.exec("ping -c 4 " + target); // Sink (CRITICAL)

        // Vulnerable case 3: Path Traversal / File Output
        System.out.println("Enter filename to write:");
        String fileName = scanner.nextLine();
        FileWriter writer = new FileWriter("/tmp/" + fileName); // Sink (HIGH)
        writer.write("data");
        writer.close();

        // Safe case 3: Empty catch block ignored exception
        try {
            int x = 10 / 0;
        } catch (Exception e) {
            // Regex rule: empty catch block
        }
        
        System.out.println("Done."); // Regex rule: System.out.println usage
    }
}
