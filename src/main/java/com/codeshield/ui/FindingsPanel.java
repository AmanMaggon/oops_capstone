package com.codeshield.ui;

import com.codeshield.model.ScanReport;
import com.codeshield.model.ScanResult;
import com.codeshield.model.Severity;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class FindingsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private List<ScanResult> currentResults;
    private DetailPanel detailPanel;
    private CodeViewerPanel codeViewerPanel;

    private JCheckBox criticalCheck;
    private JCheckBox highCheck;
    private JCheckBox infoCheck;
    private JLabel summaryLabel;

    public FindingsPanel(DetailPanel detailPanel, CodeViewerPanel codeViewerPanel) {
        this.detailPanel = detailPanel;
        this.codeViewerPanel = codeViewerPanel;
        
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Findings"));

        // 1. Summary Panel (Top)
        JPanel topPanel = new JPanel(new BorderLayout());
        summaryLabel = new JLabel("Files: 0 | Critical: 0 | High: 0 | Total: 0");
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 12));
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        topPanel.add(summaryLabel, BorderLayout.WEST);

        // 2. Filter Checkboxes
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        criticalCheck = new JCheckBox("Critical", true);
        highCheck = new JCheckBox("High", true);
        infoCheck = new JCheckBox("Info", false);
        
        filterPanel.add(new JLabel("Filter: "));
        filterPanel.add(criticalCheck);
        filterPanel.add(highCheck);
        filterPanel.add(infoCheck);
        topPanel.add(filterPanel, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);

        // 3. Table Model
        String[] columnNames = {"Severity", "File", "Line", "Variable", "Flow", "Rule"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 4. Row Coloring Renderer
        table.setDefaultRenderer(Object.class, new SeverityRenderer());

        // 5. Table Row Sorter (Filtering)
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        
        criticalCheck.addActionListener(e -> applyFilter());
        highCheck.addActionListener(e -> applyFilter());
        infoCheck.addActionListener(e -> applyFilter());

        // 6. Click Behavior
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int viewRow = table.getSelectedRow();
                if (viewRow >= 0 && currentResults != null) {
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    ScanResult result = currentResults.get(modelRow);
                    this.detailPanel.updateDetails(result);
                    this.codeViewerPanel.highlightLine(result);
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
        applyFilter();
    }

    private void applyFilter() {
        RowFilter<DefaultTableModel, Object> rf = new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                String severity = entry.getStringValue(0);
                if (severity.equals("CRITICAL") && criticalCheck.isSelected()) return true;
                if (severity.equals("HIGH") && highCheck.isSelected()) return true;
                if ((severity.equals("INFO") || severity.equals("MEDIUM") || severity.equals("LOW")) && infoCheck.isSelected()) return true;
                return false;
            }
        };
        sorter.setRowFilter(rf);
    }

    private String getDisplayRule(ScanResult r) {
        if (r.getSink() != null) {
            if (r.getSink().contains("executeQuery")) return "SQL Injection Risk";
            if (r.getSink().contains("Runtime.exec")) return "Command Injection Risk";
            if (r.getSink().contains("FileWriter")) return "Path Traversal Risk";
        }
        return r.getRuleName();
    }

    public void updateFindings(ScanReport report) {
        tableModel.setRowCount(0); // Clear table
        this.currentResults = report.getResults();

        int criticalCount = 0;
        int highCount = 0;

        for (ScanResult result : currentResults) {
            if (result.getSeverity() == Severity.CRITICAL) criticalCount++;
            if (result.getSeverity() == Severity.HIGH) highCount++;

            String flow = "";
            if (result.getSource() != null && result.getSink() != null) {
                flow = result.getSource() + " \u2192 " + result.getSink();
            }

            Object[] row = {
                    result.getSeverity().name(),
                    new java.io.File(result.getFilePath()).getName(),
                    result.getLineNumber(),
                    result.getVariable() == null ? "" : result.getVariable(),
                    flow,
                    getDisplayRule(result)
            };
            tableModel.addRow(row);
        }

        // Update Summary dynamically
        String summaryText = String.format("<html>Files: %d | <font color='red'>Critical: %d</font> | <font color='orange'>High: %d</font> | Total: %d</html>", 
            report.getTotalFilesScanned(), criticalCount, highCount, report.getTotalFindings());
        summaryLabel.setText(summaryText);
        
        applyFilter();
    }

    private class SeverityRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (isSelected) {
                return c; // Keep default selection color
            }

            String severity = (String) table.getModel().getValueAt(table.convertRowIndexToModel(row), 0);
            
            if ("CRITICAL".equals(severity)) {
                c.setBackground(ThemeManager.isDarkMode ? new Color(139, 0, 0) : new Color(255, 180, 180));
                c.setForeground(ThemeManager.isDarkMode ? Color.WHITE : Color.BLACK);
            } else if ("HIGH".equals(severity)) {
                c.setBackground(ThemeManager.isDarkMode ? new Color(204, 102, 0) : new Color(255, 220, 160));
                c.setForeground(ThemeManager.isDarkMode ? Color.WHITE : Color.BLACK);
            } else if ("MEDIUM".equals(severity)) {
                c.setBackground(ThemeManager.isDarkMode ? new Color(150, 150, 0) : new Color(255, 255, 180));
                c.setForeground(ThemeManager.isDarkMode ? Color.WHITE : Color.BLACK);
            } else {
                c.setBackground(ThemeManager.isDarkMode ? new Color(60, 60, 60) : new Color(240, 240, 240));
                c.setForeground(ThemeManager.isDarkMode ? Color.LIGHT_GRAY : Color.BLACK);
            }

            return c;
        }
    }
}
