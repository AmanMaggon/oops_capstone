package com.codeshield.db;

import com.codeshield.model.ScanReport;
import com.codeshield.model.ScanResult;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// This class handles saving and loading previous scan results from the database
public class ScanHistoryDAO {

    public static class HistoryRecord {
        public int id;
        public String timestamp;
        public int filesScanned;
        public int totalFindings;

        public HistoryRecord(int id, String timestamp, int filesScanned, int totalFindings) {
            this.id = id;
            this.timestamp = timestamp;
            this.filesScanned = filesScanned;
            this.totalFindings = totalFindings;
        }
    }

    public List<HistoryRecord> getAllHistory() {
        List<HistoryRecord> historyList = new ArrayList<>();
        String sql = "SELECT * FROM scan_history ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                historyList.add(new HistoryRecord(
                        rs.getInt("id"),
                        rs.getString("timestamp"),
                        rs.getInt("files_scanned"),
                        rs.getInt("total_findings")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return historyList;
    }

    public void saveReport(ScanReport report) {
        String insertHistorySql = "INSERT INTO scan_history (timestamp, files_scanned, total_findings) VALUES (?, ?, ?)";
        String insertFindingSql = "INSERT INTO findings (history_id, file_path, line_number, rule_name, severity, description, suggestion, variable, source, sink) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // Start transaction

            long historyId = -1;
            try (PreparedStatement pstmtHistory = conn.prepareStatement(insertHistorySql, Statement.RETURN_GENERATED_KEYS)) {
                pstmtHistory.setString(1, report.getScanTime().toString());
                pstmtHistory.setInt(2, report.getTotalFilesScanned());
                pstmtHistory.setInt(3, report.getTotalFindings());
                pstmtHistory.executeUpdate();

                try (ResultSet generatedKeys = pstmtHistory.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        historyId = generatedKeys.getLong(1);
                    }
                }
            }

            if (historyId != -1) {
                try (PreparedStatement pstmtFinding = conn.prepareStatement(insertFindingSql)) {
                    for (ScanResult result : report.getResults()) {
                        pstmtFinding.setLong(1, historyId);
                        pstmtFinding.setString(2, result.getFilePath());
                        pstmtFinding.setInt(3, result.getLineNumber());
                        pstmtFinding.setString(4, result.getRuleName());
                        pstmtFinding.setString(5, result.getSeverity().name());
                        pstmtFinding.setString(6, result.getDescription());
                        pstmtFinding.setString(7, result.getSuggestion());
                        pstmtFinding.setString(8, result.getVariable());
                        pstmtFinding.setString(9, result.getSource());
                        pstmtFinding.setString(10, result.getSink());
                        pstmtFinding.addBatch();
                    }
                    pstmtFinding.executeBatch();
                }
            }

            conn.commit(); // Commit transaction
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
