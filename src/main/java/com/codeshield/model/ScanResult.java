package com.codeshield.model;

public class ScanResult {
    private String filePath;
    private int lineNumber;
    private String ruleName;
    private Severity severity;
    private String description;
    private String suggestion;
    
    // For Data Flow / Source-Sink
    private String variable;
    private String source;
    private String sink;

    public ScanResult(String filePath, int lineNumber, String ruleName, Severity severity, 
                      String description, String suggestion) {
        this.filePath = filePath;
        this.lineNumber = lineNumber;
        this.ruleName = ruleName;
        this.severity = severity;
        this.description = description;
        this.suggestion = suggestion;
    }

    public ScanResult(String filePath, int lineNumber, String ruleName, Severity severity, 
                      String description, String suggestion, String variable, String source, String sink) {
        this(filePath, lineNumber, ruleName, severity, description, suggestion);
        this.variable = variable;
        this.source = source;
        this.sink = sink;
    }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public int getLineNumber() { return lineNumber; }
    public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }

    public String getRuleName() { return ruleName; }
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }

    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }

    public String getVariable() { return variable; }
    public void setVariable(String variable) { this.variable = variable; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getSink() { return sink; }
    public void setSink(String sink) { this.sink = sink; }
}
