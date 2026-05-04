package com.codeshield.ui;

import com.codeshield.db.RuleDAO;
import com.codeshield.engine.RuleEngine;
import com.codeshield.model.VulnerabilityRule;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// This panel provides a simple UI to view the regex rules
public class RuleEditorPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private RuleDAO ruleDAO;

    public RuleEditorPanel(RuleEngine ruleEngine) {
        this.ruleDAO = new RuleDAO();

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        tableModel = new DefaultTableModel(new String[]{"Name", "Regex", "Severity"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        loadRulesToTable();

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel title = new JLabel("Rules are configurable using regex patterns (stored in database)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        topPanel.add(title, BorderLayout.WEST);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadRulesToTable() {
        tableModel.setRowCount(0);
        for (VulnerabilityRule rule : ruleDAO.getAllRules()) {
            tableModel.addRow(new Object[]{rule.getName(), rule.getRegex(), rule.getSeverity()});
        }
    }
}
