package com.codeshield.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// This class handles the SQLite database connection and table creation
public class DBConnection {
    private static final String DB_URL = "jdbc:sqlite:./codeshield.db";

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

            insertDefaultRules(conn);

        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
    }

    private static void insertDefaultRules(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            // Check if rules exist
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM rules");
            if (rs.next() && rs.getInt(1) == 0) {
                String sql = "INSERT INTO rules (name, regex, severity, description, suggestion, cwe) VALUES (?, ?, ?, ?, ?, ?)";
                try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, "Hardcoded Password");
                    pstmt.setString(2, "(?i)(password|passwd|pwd)\\s*=\\s*[\"''].+[\"'']");
                    pstmt.setString(3, "CRITICAL");
                    pstmt.setString(4, "Hardcoded passwords found in source code.");
                    pstmt.setString(5, "Store passwords in secure configuration files or environment variables.");
                    pstmt.setString(6, "CWE-259");
                    pstmt.addBatch();

                    pstmt.setString(1, "Empty Catch Block");
                    pstmt.setString(2, "catch\\s*\\([^{]*\\)\\s*\\{\\s*\\}");
                    pstmt.setString(3, "MEDIUM");
                    pstmt.setString(4, "Empty catch block ignores exceptions.");
                    pstmt.setString(5, "Log the exception or handle it appropriately.");
                    pstmt.setString(6, "CWE-395");
                    pstmt.addBatch();

                    pstmt.setString(1, "System.out.println Usage");
                    pstmt.setString(2, "System\\.out\\.println");
                    pstmt.setString(3, "INFO");
                    pstmt.setString(4, "Usage of System.out.println instead of a logger.");
                    pstmt.setString(5, "Use a proper logging framework like SLF4J or Log4J.");
                    pstmt.setString(6, "CWE-532");
                    pstmt.addBatch();

                    pstmt.executeBatch();
                }
            }
        }
    }

}
