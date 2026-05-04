package com.codeshield.ui;

import com.codeshield.db.ScanHistoryDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

// This panel displays the history of previous scans
public class HistoryPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private ScanHistoryDAO historyDAO;

    public HistoryPanel(ScanHistoryDAO historyDAO) {
        this.historyDAO = historyDAO;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Scan History"));

        tableModel = new DefaultTableModel(new String[]{"ID", "Timestamp", "Files Scanned", "Total Findings"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel title = new JLabel("Scan History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        topPanel.add(title, BorderLayout.WEST);

        JButton refreshBtn = new JButton("\u21BB Refresh History");
        refreshBtn.addActionListener(e -> loadHistory());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(refreshBtn);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        loadHistory();
    }

    public void loadHistory() {
        tableModel.setRowCount(0);
        List<ScanHistoryDAO.HistoryRecord> records = historyDAO.getAllHistory();
        for (ScanHistoryDAO.HistoryRecord record : records) {
            tableModel.addRow(new Object[]{
                    record.id,
                    record.timestamp,
                    record.filesScanned,
                    record.totalFindings
            });
        }
    }
}
