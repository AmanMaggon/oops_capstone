package com.codeshield.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static final String DB_URL = "jdbc:sqlite:codeshield.db";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Create rules table
            String createRulesTable = "CREATE TABLE IF NOT EXISTS rules (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "regex TEXT," +
                    "severity TEXT NOT NULL," +
                    "description TEXT," +
                    "suggestion TEXT," +
                    "cwe TEXT" +
                    ");";
            stmt.execute(createRulesTable);

            // Create scan_history table
            String createScanHistoryTable = "CREATE TABLE IF NOT EXISTS scan_history (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "timestamp TEXT NOT NULL," +
                    "files_scanned INTEGER," +
                    "total_findings INTEGER" +
                    ");";
            stmt.execute(createScanHistoryTable);

            // Create findings table
            String createFindingsTable = "CREATE TABLE IF NOT EXISTS findings (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "history_id INTEGER," +
                    "file_path TEXT," +
                    "line_number INTEGER," +
                    "rule_name TEXT," +
                    "severity TEXT," +
                    "description TEXT," +
                    "suggestion TEXT," +
                    "variable TEXT," +
                    "source TEXT," +
                    "sink TEXT," +
                    "FOREIGN KEY(history_id) REFERENCES scan_history(id)" +
                    ");";
            stmt.execute(createFindingsTable);

            // Create users table
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password TEXT NOT NULL" +
                    ");";
            stmt.execute(createUsersTable);

            insertDefaultRules(conn);
            insertDefaultUser(conn);

        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
    }

    private static void insertDefaultRules(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            // Check if rules exist
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM rules");
            if (rs.next() && rs.getInt(1) == 0) {
                // Insert some default regex rules
                stmt.execute("INSERT INTO rules (name, regex, severity, description, suggestion, cwe) VALUES " +
                        "('Hardcoded Password', '(?i)(password|passwd|pwd)\\s*=\\s*[\"\\''].+[\"\\'']', 'CRITICAL', 'Hardcoded passwords found in source code.', 'Store passwords in secure configuration files or environment variables.', 'CWE-259')," +
                        "('Empty Catch Block', 'catch\\s*\\([^{]*\\)\\s*\\{\\s*\\}', 'MEDIUM', 'Empty catch block ignores exceptions.', 'Log the exception or handle it appropriately.', 'CWE-395')," +
                        "('System.out.println Usage', 'System\\.out\\.println', 'INFO', 'Usage of System.out.println instead of a logger.', 'Use a proper logging framework like SLF4J or Log4J.', 'CWE-532')");
            }
        }
    }

    private static void insertDefaultUser(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next() && rs.getInt(1) == 0) {
                // Insert default admin user. 
                // In a production app, passwords should be hashed (e.g., BCrypt). Keeping simple for capstone.
                stmt.execute("INSERT INTO users (username, password) VALUES ('admin', 'admin123')");
            }
        }
    }
}
