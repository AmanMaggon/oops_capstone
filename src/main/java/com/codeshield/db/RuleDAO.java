package com.codeshield.db;

import com.codeshield.model.Severity;
import com.codeshield.model.VulnerabilityRule;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// This class handles database operations for vulnerability rules
public class RuleDAO {

    // Execute query to fetch all rules from the database
    public List<VulnerabilityRule> getAllRules() {
        List<VulnerabilityRule> rules = new ArrayList<>();
        String sql = "SELECT * FROM rules";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                rules.add(new VulnerabilityRule(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("regex"),
                        Severity.valueOf(rs.getString("severity")),
                        rs.getString("description"),
                        rs.getString("suggestion"),
                        rs.getString("cwe")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rules;
    }

    public void addRule(VulnerabilityRule rule) {
        String sql = "INSERT INTO rules (name, regex, severity, description, suggestion, cwe) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, rule.getName());
            pstmt.setString(2, rule.getRegex());
            pstmt.setString(3, rule.getSeverity().name());
            pstmt.setString(4, rule.getDescription());
            pstmt.setString(5, rule.getSuggestion());
            pstmt.setString(6, rule.getCwe());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateRule(VulnerabilityRule rule) {
        String sql = "UPDATE rules SET name=?, regex=?, severity=?, description=?, suggestion=?, cwe=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, rule.getName());
            pstmt.setString(2, rule.getRegex());
            pstmt.setString(3, rule.getSeverity().name());
            pstmt.setString(4, rule.getDescription());
            pstmt.setString(5, rule.getSuggestion());
            pstmt.setString(6, rule.getCwe());
            pstmt.setInt(7, rule.getId());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteRule(int id) {
        String sql = "DELETE FROM rules WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
