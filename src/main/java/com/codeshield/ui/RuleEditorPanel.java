package com.codeshield.ui;

import com.codeshield.db.RuleDAO;
import com.codeshield.engine.RuleEngine;
import com.codeshield.model.Severity;
import com.codeshield.model.VulnerabilityRule;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RuleEditorPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private RuleDAO ruleDAO;
    private RuleEngine ruleEngine;

    public RuleEditorPanel(RuleEngine ruleEngine) {
        this.ruleEngine = ruleEngine;
        this.ruleDAO = new RuleDAO();

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Rule Editor"));

        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Regex", "Severity"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        loadRulesToTable();

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel title = new JLabel("Manage Detection Rules");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        topPanel.add(title, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBtn = new JButton("+ Add Rule");
        JButton delBtn = new JButton("\u2212 Delete Rule");

        addBtn.addActionListener(e -> showAddDialog());
        delBtn.addActionListener(e -> deleteSelectedRule());

        buttonPanel.add(addBtn);
        buttonPanel.add(delBtn);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadRulesToTable() {
        tableModel.setRowCount(0);
        for (VulnerabilityRule rule : ruleDAO.getAllRules()) {
            tableModel.addRow(new Object[]{rule.getId(), rule.getName(), rule.getRegex(), rule.getSeverity()});
        }
    }

    private void showAddDialog() {
        JTextField nameField = new JTextField(20);
        JTextField regexField = new JTextField(20);
        JComboBox<Severity> severityCombo = new JComboBox<>(Severity.values());
        JTextField descField = new JTextField(20);
        JTextField suggField = new JTextField(20);
        JTextField cweField = new JTextField(10);

        JPanel panel = new JPanel(new GridLayout(6, 2));
        panel.add(new JLabel("Name:")); panel.add(nameField);
        panel.add(new JLabel("Regex:")); panel.add(regexField);
        panel.add(new JLabel("Severity:")); panel.add(severityCombo);
        panel.add(new JLabel("Description:")); panel.add(descField);
        panel.add(new JLabel("Suggestion:")); panel.add(suggField);
        panel.add(new JLabel("CWE:")); panel.add(cweField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Rule", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            VulnerabilityRule newRule = new VulnerabilityRule(
                    0,
                    nameField.getText(),
                    regexField.getText(),
                    (Severity) severityCombo.getSelectedItem(),
                    descField.getText(),
                    suggField.getText(),
                    cweField.getText()
            );
            ruleDAO.addRule(newRule);
            ruleEngine.reloadRules();
            loadRulesToTable();
        }
    }

    private void deleteSelectedRule() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            int id = (int) tableModel.getValueAt(row, 0);
            int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this rule?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                ruleDAO.deleteRule(id);
                ruleEngine.reloadRules();
                loadRulesToTable();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a rule to delete.");
        }
    }
}
