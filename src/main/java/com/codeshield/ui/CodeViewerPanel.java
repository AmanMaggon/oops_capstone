package com.codeshield.ui;

import com.codeshield.model.ScanReport;
import com.codeshield.model.ScanResult;
import com.codeshield.model.Severity;
import com.codeshield.util.SyntaxHighlighter;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

// This panel displays the loaded source code and highlights vulnerable lines
public class CodeViewerPanel extends JPanel {

    private JTextPane textPane;
    private Highlighter highlighter;
    private String currentFilePath;
    private Map<Integer, ScanResult> lineToResultMap;

    public CodeViewerPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Source Code"));
        lineToResultMap = new HashMap<>();

        textPane = new JTextPane() {
            @Override
            public String getToolTipText(MouseEvent e) {
                int offset = viewToModel2D(e.getPoint());
                try {
                    int line = getDocument().getDefaultRootElement().getElementIndex(offset) + 1;
                    if (lineToResultMap.containsKey(line)) {
                        ScanResult res = lineToResultMap.get(line);
                        if (res.getSource() != null && res.getSink() != null) {
                            return "Flow: " + res.getSource() + " \u2192 " + res.getSink() + " (" + res.getRuleName() + ")";
                        }
                        return res.getRuleName();
                    }
                } catch (Exception ex) {
                    // Ignore
                }
                return null;
            }
        };
        textPane.setEditable(false);
        textPane.setFont(new Font("Monospaced", Font.PLAIN, 14));
        ToolTipManager.sharedInstance().registerComponent(textPane);
        
        highlighter = textPane.getHighlighter();

        JScrollPane scrollPane = new JScrollPane(textPane);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void loadFile(String filePath) {
        try {
            this.currentFilePath = filePath;
            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            textPane.setText(content);
            SyntaxHighlighter.highlight(textPane);
            textPane.setCaretPosition(0);
            highlighter.removeAllHighlights();
            lineToResultMap.clear();
        } catch (IOException e) {
            textPane.setText("Error loading file: " + e.getMessage());
        }
    }

    public void loadReportMetadata(ScanReport report) {
        lineToResultMap.clear();
        if (report != null && report.getResults() != null) {
            for (ScanResult r : report.getResults()) {
                if (r.getFilePath().equals(currentFilePath)) {
                    lineToResultMap.put(r.getLineNumber(), r);
                }
            }
        }
    }

    public void highlightLine(ScanResult result) {
        if (result == null || !result.getFilePath().equals(currentFilePath)) {
            return;
        }

        highlighter.removeAllHighlights();

        try {
            int lineIndex = result.getLineNumber() - 1;
            int startOffset = getLineStartOffset(lineIndex);
            int endOffset = getLineEndOffset(lineIndex);

            Color hlColor = getColorForSeverity(result.getSeverity());
            highlighter.addHighlight(startOffset, endOffset, new DefaultHighlighter.DefaultHighlightPainter(hlColor));

            // Scroll to visibility
            Rectangle viewRect = textPane.modelToView(startOffset);
            if (viewRect != null) {
                textPane.scrollRectToVisible(viewRect);
            }

        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    private Color getColorForSeverity(Severity severity) {
        switch (severity) {
            case CRITICAL: return new Color(255, 100, 100);
            case HIGH: return new Color(255, 170, 60);
            case MEDIUM: return new Color(255, 255, 100);
            case LOW: return new Color(100, 100, 255);
            default: return new Color(200, 200, 200);
        }
    }

    private int getLineStartOffset(int line) throws BadLocationException {
        javax.swing.text.Element root = textPane.getDocument().getDefaultRootElement();
        line = Math.max(0, Math.min(line, root.getElementCount() - 1));
        return root.getElement(line).getStartOffset();
    }

    private int getLineEndOffset(int line) throws BadLocationException {
        javax.swing.text.Element root = textPane.getDocument().getDefaultRootElement();
        line = Math.max(0, Math.min(line, root.getElementCount() - 1));
        return root.getElement(line).getEndOffset();
    }
}
