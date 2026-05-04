package com.codeshield.engine;

import com.codeshield.model.ScanResult;
import com.codeshield.model.VulnerabilityRule;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// This class runs regex patterns against code to find basic vulnerabilities
public class PatternMatcher {

    public static List<ScanResult> match(List<String> lines, String filePath, List<VulnerabilityRule> rules) {
        List<ScanResult> findings = new ArrayList<>();

        for (VulnerabilityRule rule : rules) {
            Pattern pattern = Pattern.compile(rule.getRegex());

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isEmpty()) continue; // Skip empty lines (could be removed comments)

                Matcher matcher = pattern.matcher(line);
                if (matcher.find()) {
                    findings.add(new ScanResult(
                            filePath,
                            i + 1, // 1-indexed
                            rule.getName(),
                            rule.getSeverity(),
                            rule.getDescription(),
                            rule.getSuggestion()
                    ));
                }
            }
        }

        return findings;
    }
}
