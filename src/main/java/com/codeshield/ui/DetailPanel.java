package com.codeshield.ui;

import com.codeshield.model.ScanResult;

import javax.swing.*;
import java.awt.*;

// This panel displays detailed information about a selected vulnerability
public class DetailPanel extends JPanel {

    private JLabel titleLabel;
    private JLabel locationLabel;
    private JTextArea flowArea;
    private JTextArea descArea;
    private JTextArea fixArea;

    public DetailPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Finding Details"));

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        titleLabel = new JLabel("Select a finding to view details.");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(UIManager.getColor("Label.foreground"));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(10));

        // Location
        locationLabel = new JLabel("");
        locationLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        locationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(locationLabel);
        contentPanel.add(Box.createVerticalStrut(20));

        // Flow
        contentPanel.add(createSectionHeader("Data Flow:"));
        flowArea = createTextArea();
        contentPanel.add(flowArea);
        contentPanel.add(Box.createVerticalStrut(20));

        // Description
        contentPanel.add(createSectionHeader("Description:"));
        descArea = createTextArea();
        contentPanel.add(descArea);
        contentPanel.add(Box.createVerticalStrut(20));

        // Fix
        contentPanel.add(createSectionHeader("Fix / Suggestion:"));
        fixArea = createTextArea();
        contentPanel.add(fixArea);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);
    }

    private JLabel createSectionHeader(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextArea createTextArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 0));
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }

    private String getDisplayRule(ScanResult r) {
        if (r.getSink() != null) {
            if (r.getSink().contains("executeQuery")) return "SQL Injection Risk";
            if (r.getSink().contains("Runtime.exec")) return "Command Injection Risk";
            if (r.getSink().contains("FileWriter")) return "Path Traversal Risk";
        }
        return r.getRuleName();
    }

    public void updateDetails(ScanResult result) {
        if (result == null) {
            titleLabel.setText("Select a finding to view details.");
            locationLabel.setText("");
            flowArea.setText("");
            descArea.setText("");
            fixArea.setText("");
            return;
        }

        titleLabel.setText("\u26A0 Vulnerability: " + getDisplayRule(result));
        locationLabel.setText("File: " + new java.io.File(result.getFilePath()).getName() + " (Line: " + result.getLineNumber() + ")");

        if (result.getVariable() != null && !result.getVariable().isEmpty()) {
            flowArea.setText(result.getSource() + "\n\u2193\n" + result.getVariable() + "\n\u2193\n" + result.getSink());
        } else {
            flowArea.setText("N/A (Static Match)");
        }

        descArea.setText(result.getDescription());
        fixArea.setText(result.getSuggestion());
        
        // Ensure UI refreshes properly
        revalidate();
        repaint();
    }
}
