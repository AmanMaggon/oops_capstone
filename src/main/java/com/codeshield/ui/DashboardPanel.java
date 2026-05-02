package com.codeshield.ui;

import com.codeshield.model.ScanReport;
import com.codeshield.model.ScanResult;
import com.codeshield.model.Severity;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private JLabel filesLabel;
    private JLabel totalLabel;
    private JLabel criticalLabel;
    private JLabel highLabel;

    public DashboardPanel() {
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("Scan Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 20, 20));

        filesLabel = createCard(cardsPanel, "Files Scanned", UIManager.getColor("Label.foreground"));
        totalLabel = createCard(cardsPanel, "Total Findings", UIManager.getColor("Label.foreground"));
        criticalLabel = createCard(cardsPanel, "CRITICAL", new Color(255, 100, 100));
        highLabel = createCard(cardsPanel, "HIGH", new Color(255, 170, 60));

        add(cardsPanel, BorderLayout.CENTER);
    }

    private JLabel createCard(JPanel parent, String title, Color valueColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor") != null ? UIManager.getColor("Component.borderColor") : Color.GRAY, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Attempt to make cards pop slightly by using a slightly different background if available
        Color bg = UIManager.getColor("Panel.background");
        if (bg != null) card.setBackground(bg.brighter());

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel valueLabel = new JLabel("0");
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        if (valueColor != null) {
            valueLabel.setForeground(valueColor);
        }

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        parent.add(card);

        return valueLabel;
    }

    public void updateDashboard(ScanReport report) {
        filesLabel.setText(String.valueOf(report.getTotalFilesScanned()));
        totalLabel.setText(String.valueOf(report.getTotalFindings()));

        long criticalCount = 0;
        long highCount = 0;

        if (report.getTotalFindings() > 0) {
            criticalCount = report.getResults().stream().filter(r -> r.getSeverity() == Severity.CRITICAL).count();
            highCount = report.getResults().stream().filter(r -> r.getSeverity() == Severity.HIGH).count();
        }

        criticalLabel.setText(String.valueOf(criticalCount));
        highLabel.setText(String.valueOf(highCount));
        
        revalidate();
        repaint();
    }
}
