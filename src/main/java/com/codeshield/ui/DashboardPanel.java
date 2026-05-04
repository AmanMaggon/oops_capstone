package com.codeshield.ui;

import com.codeshield.model.ScanReport;
import com.codeshield.model.Severity;

import javax.swing.*;
import java.awt.*;

// This panel displays a simple overview of scan statistics
public class DashboardPanel extends JPanel {

    private JLabel filesLabel;
    private JLabel totalLabel;
    private JLabel criticalLabel;
    private JLabel highLabel;

    public DashboardPanel() {
        setLayout(new GridBagLayout());
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Scan Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(title);
        contentPanel.add(Box.createVerticalStrut(40));

        filesLabel = createLabel("Files Scanned: 0");
        totalLabel = createLabel("Total Findings: 0");
        contentPanel.add(filesLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(totalLabel);
        
        contentPanel.add(Box.createVerticalStrut(30));

        JPanel severityPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        criticalLabel = new JLabel("Critical: 0");
        criticalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        criticalLabel.setForeground(new Color(220, 50, 50));
        
        highLabel = new JLabel("High: 0");
        highLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        highLabel.setForeground(new Color(220, 140, 20));
        
        severityPanel.add(criticalLabel);
        severityPanel.add(highLabel);
        contentPanel.add(severityPanel);

        add(contentPanel); // Center in GridBagLayout
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    public void updateDashboard(ScanReport report) {
        filesLabel.setText("Files Scanned: " + report.getTotalFilesScanned());
        totalLabel.setText("Total Findings: " + report.getTotalFindings());

        long criticalCount = 0;
        long highCount = 0;

        if (report.getTotalFindings() > 0) {
            criticalCount = report.getResults().stream().filter(r -> r.getSeverity() == Severity.CRITICAL).count();
            highCount = report.getResults().stream().filter(r -> r.getSeverity() == Severity.HIGH).count();
        }

        criticalLabel.setText("Critical: " + criticalCount);
        highLabel.setText("High: " + highCount);
        
        revalidate();
        repaint();
    }
}
