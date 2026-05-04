package com.codeshield.ui;

import com.codeshield.db.DBConnection;
import com.codeshield.db.ScanHistoryDAO;
import com.codeshield.engine.CodeScanner;
import com.codeshield.engine.RuleEngine;
import com.codeshield.model.ScanReport;
import com.codeshield.util.ReportExporter;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

// This is the main application window that holds all the different tabs
public class MainFrame extends JFrame {

    private CodeScanner scanner;
    private RuleEngine ruleEngine;
    private ScanHistoryDAO historyDAO;

    private CodeViewerPanel codeViewerPanel;
    private FindingsPanel findingsPanel;
    private DetailPanel detailPanel;
    private DashboardPanel dashboardPanel;
    private RuleEditorPanel ruleEditorPanel;
    private HistoryPanel historyPanel;

    private JTabbedPane mainTabbedPane;
    private JLabel statusLabel;

    public MainFrame() {
        setTitle("CodeShield \u2013 Static Code Security Analyzer");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initialize Core Components
        ruleEngine = new RuleEngine();
        ruleEngine.loadRules();
        scanner = new CodeScanner();
        historyDAO = new ScanHistoryDAO();

        initUI();
    }

    private void initUI() {
        // Toolbar
        JToolBar toolBar = new JToolBar();
        JButton btnOpenFile = new JButton("Scan File");
        JButton btnOpenDir = new JButton("Scan Directory");
        JButton btnExport = new JButton("Export CSV");
        
        statusLabel = new JLabel(" Idle ");
        statusLabel.setForeground(Color.GRAY);

        toolBar.add(btnOpenFile);
        toolBar.add(btnOpenDir);
        toolBar.addSeparator();
        toolBar.add(btnExport);
        toolBar.add(Box.createHorizontalGlue());
        toolBar.add(statusLabel);

        add(toolBar, BorderLayout.NORTH);

        // Panels
        codeViewerPanel = new CodeViewerPanel();
        detailPanel = new DetailPanel();
        findingsPanel = new FindingsPanel(detailPanel, codeViewerPanel);
        dashboardPanel = new DashboardPanel();
        ruleEditorPanel = new RuleEditorPanel(ruleEngine);
        historyPanel = new HistoryPanel(historyDAO);

        // Split Panes for Scanner View
        JSplitPane splitRight = new JSplitPane(JSplitPane.VERTICAL_SPLIT, findingsPanel, detailPanel);
        splitRight.setResizeWeight(0.5);

        JSplitPane splitMain = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, codeViewerPanel, splitRight);
        splitMain.setResizeWeight(0.7);

        // Tabs
        mainTabbedPane = new JTabbedPane();
        mainTabbedPane.addTab("Scanner", splitMain);
        mainTabbedPane.addTab("Dashboard", dashboardPanel);
        mainTabbedPane.addTab("Rule Editor", ruleEditorPanel);
        mainTabbedPane.addTab("Scan History", historyPanel);

        add(mainTabbedPane, BorderLayout.CENTER);

        // Actions
        btnOpenFile.addActionListener(e -> scanFile());
        btnOpenDir.addActionListener(e -> scanDirectory());
        btnExport.addActionListener(e -> exportReport());
    }

    private ScanReport lastReport;

    private void scanFile() {
        JFileChooser fileChooser = new JFileChooser(new File("."));
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            codeViewerPanel.loadFile(file.getAbsolutePath());
            
            lastReport = scanner.scanFile(file.getAbsolutePath());
            historyDAO.saveReport(lastReport);
            
            codeViewerPanel.loadReportMetadata(lastReport);
            findingsPanel.updateFindings(lastReport);
            dashboardPanel.updateDashboard(lastReport);
            historyPanel.loadHistory();
            mainTabbedPane.setSelectedIndex(0);
            
            JOptionPane.showMessageDialog(this, "Scan complete! Found " + lastReport.getTotalFindings() + " issues.");
        } else {
            JOptionPane.showMessageDialog(this, "No file selected for scanning.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void scanDirectory() {
        JFileChooser fileChooser = new JFileChooser(new File("."));
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File dir = fileChooser.getSelectedFile();
            
            lastReport = scanner.scanDirectory(dir.getAbsolutePath());
            historyDAO.saveReport(lastReport);
            
            codeViewerPanel.loadReportMetadata(lastReport);
            findingsPanel.updateFindings(lastReport);
            dashboardPanel.updateDashboard(lastReport);
            historyPanel.loadHistory();
            mainTabbedPane.setSelectedIndex(1); // Go to dashboard for dir scan
            
            JOptionPane.showMessageDialog(this, "Directory scan complete! Found " + lastReport.getTotalFindings() + " issues across " + lastReport.getTotalFilesScanned() + " files.");
        } else {
            JOptionPane.showMessageDialog(this, "No directory selected for scanning.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void exportReport() {
        if (lastReport == null || lastReport.getTotalFindings() == 0) {
            JOptionPane.showMessageDialog(this, "No findings to export.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser(new File("."));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String path = fileChooser.getSelectedFile().getAbsolutePath();
                if (!path.endsWith(".csv")) path += ".csv";
                ReportExporter.exportToCSV(lastReport, path);
                JOptionPane.showMessageDialog(this, "Export successful!");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Ensure database and tables are created on startup
        DBConnection.initializeDatabase();
        
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
