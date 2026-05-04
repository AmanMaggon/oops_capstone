package com.codeshield.engine;

import com.codeshield.model.ScanReport;
import com.codeshield.model.ScanResult;
import com.codeshield.model.VulnerabilityRule;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CodeScanner {

    // Scanner orchestrates:
    // 1. File reading
    // 2. Pattern matching
    // 3. Source-sink analysis
    // 4. Result generation
    private RuleEngine ruleEngine;

    public CodeScanner() {
        this.ruleEngine = new RuleEngine();
        this.ruleEngine.loadRules();
    }

    public ScanReport scanFile(String filePath) {
        ScanReport report = new ScanReport();
        report.setTotalFilesScanned(1);

        try {
            List<String> tokens = FileTokenizer.tokenize(Paths.get(filePath));
            
            // 1. Run Regex Pattern Matching
            List<VulnerabilityRule> activeRules = ruleEngine.getActiveRules();
            List<ScanResult> patternResults = PatternMatcher.match(tokens, filePath, activeRules);
            for (ScanResult res : patternResults) {
                report.addResult(res);
            }

            // 2. Run Source-Sink Data Flow Matching
            List<ScanResult> dataFlowResults = SourceSinkMatcher.match(tokens, filePath, null);
            for (ScanResult res : dataFlowResults) {
                report.addResult(res);
            }

        } catch (IOException e) {
            System.err.println("Error reading file: " + filePath);
        }

        return report;
    }

    public ScanReport scanDirectory(String dirPath) {
        ScanReport overallReport = new ScanReport();
        int filesScanned = 0;

        try (Stream<Path> paths = Files.walk(Paths.get(dirPath))) {
            List<Path> javaFiles = paths
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());

            for (Path path : javaFiles) {
                ScanReport singleReport = scanFile(path.toString());
                for (ScanResult res : singleReport.getResults()) {
                    overallReport.addResult(res);
                }
                filesScanned++;
            }
        } catch (IOException e) {
            System.err.println("Error reading directory: " + dirPath);
        }

        overallReport.setTotalFilesScanned(filesScanned);
        return overallReport;
    }
}
