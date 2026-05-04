package com.codeshield.engine;

import com.codeshield.model.ScanResult;
import com.codeshield.model.Severity;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SourceSinkMatcher {

    // SOURCE: where user input enters the program
    // Example: scanner.nextLine()
    private static final Set<String> KNOWN_SOURCES = new HashSet<>(Arrays.asList(
            "nextLine", "next", "nextInt", "readLine", "getParameter", "System.console().readLine"
    ));

    // SINK: where unsafe execution happens
    // Example: executeQuery(), Runtime.exec()
    private static final Map<String, Severity> KNOWN_SINKS = new HashMap<>();
    static {
        KNOWN_SINKS.put("executeQuery", Severity.CRITICAL); // SQLi
        KNOWN_SINKS.put("executeUpdate", Severity.CRITICAL); // SQLi
        KNOWN_SINKS.put("execute", Severity.CRITICAL); // SQLi
        KNOWN_SINKS.put("Runtime.exec", Severity.CRITICAL); // Command Injection
        KNOWN_SINKS.put("ProcessBuilder", Severity.CRITICAL); // Command Injection
        KNOWN_SINKS.put("FileWriter", Severity.HIGH); // Path Traversal / File Inclusion
        KNOWN_SINKS.put("FileOutputStream", Severity.HIGH); // Path Traversal
        KNOWN_SINKS.put("Class.forName", Severity.HIGH); // Reflection Injection
    }

    // GOAL:
    // Detect if data from a source reaches a sink
    public static List<ScanResult> match(List<String> methodLines, String filePath, Set<String> additionalWrapperSources) {
        List<ScanResult> findings = new ArrayList<>();
        Set<String> taintedVariables = new HashSet<>();
        Map<String, String> taintSourceMap = new HashMap<>();

        Set<String> allSources = new HashSet<>(KNOWN_SOURCES);
        if (additionalWrapperSources != null) {
            allSources.addAll(additionalWrapperSources);
        }

        for (int i = 0; i < methodLines.size(); i++) {
            String line = methodLines.get(i);
            if (line.isEmpty()) continue;

            // Simple basic control flow unwrapping for one-liners: if (cond) statement;
            if (line.startsWith("if ") || line.startsWith("if(")) {
                int closeParen = line.indexOf(')');
                if (closeParen != -1 && closeParen < line.length() - 1 && !line.endsWith("{")) {
                    // Extract the statement part
                    line = line.substring(closeParen + 1).trim();
                }
            }

            // 1. Detect Assignments / Taint Propagation
            if (line.contains("=")) {
                String[] parts = line.split("=", 2);
                String lhs = parts[0].trim();
                String rhs = parts[1].trim();

                // Extract variable name from LHS (e.g., "String name" -> "name")
                String varName = extractVariableName(lhs);

                if (varName != null) {
                    boolean isTainted = false;
                    String sourceRef = null;

                    // Check if RHS calls a known source
                    for (String source : allSources) {
                        if (rhs.contains(source + "(") || rhs.contains(source + " (")) {
                            isTainted = true;
                            sourceRef = source;
                            break;
                        }
                    }

                    // Check if RHS uses an already tainted variable
                    if (!isTainted) {
                        for (String tainted : taintedVariables) {
                            // ensure it matches as a whole word, not part of another string
                            if (rhs.matches(".*\\b" + Pattern.quote(tainted) + "\\b.*")) {
                                isTainted = true;
                                sourceRef = taintSourceMap.get(tainted); // propagate original source
                                break;
                            }
                        }
                    }

                    if (isTainted) {
                        taintedVariables.add(varName);
                        taintSourceMap.put(varName, sourceRef != null ? sourceRef : "unknown_source");
                    } else {
                        // If it's reassigned to a safe value, untaint (simplified)
                        taintedVariables.remove(varName);
                        taintSourceMap.remove(varName);
                    }
                }
            }

            // 2. Detect Sinks
            for (Map.Entry<String, Severity> sinkEntry : KNOWN_SINKS.entrySet()) {
                String sink = sinkEntry.getKey();
                
                // Match exact method name or class instantiation using regex
                Pattern sinkPattern = Pattern.compile("\\b" + Pattern.quote(sink) + "\\s*\\(");
                Matcher matcher = sinkPattern.matcher(line);
                
                if (matcher.find()) {
                    // Extract arguments inside ()
                    int startArgs = matcher.end();
                    int endArgs = line.lastIndexOf(')');
                    
                    if (startArgs != -1 && endArgs != -1 && startArgs <= endArgs) {
                        String args = line.substring(startArgs, endArgs).trim();
                        
                        if (!isPurelyConstant(args)) {
                            // Check if args contain tainted variable
                            for (String tainted : taintedVariables) {
                                if (args.matches(".*\\b" + Pattern.quote(tainted) + "\\b.*")) {
                                    
                                    String source = taintSourceMap.get(tainted);
                                    
                                    findings.add(new ScanResult(
                                            filePath,
                                            i + 1,
                                            "Data Flow Vulnerability",
                                            sinkEntry.getValue(),
                                            "Unsanitized user input reaches a sensitive sink (" + sink + ").",
                                            "Validate and sanitize input before using it in " + sink + ".",
                                            tainted,
                                            source,
                                            sink
                                    ));
                                    break; // Report once per line/sink
                                }
                            }
                        }
                    }
                }
            }
        }

        return findings;
    }

    private static String extractVariableName(String lhs) {
        String[] tokens = lhs.split("\\s+");
        if (tokens.length > 0) {
            // Usually the last token is the variable name (e.g., "String foo" or just "foo")
            String varName = tokens[tokens.length - 1];
            // Remove any array brackets or casts
            varName = varName.replaceAll("[\\[\\]]", "");
            return varName;
        }
        return null;
    }

    private static boolean isPurelyConstant(String args) {
        // Remove string literals "..."
        String noStrings = args.replaceAll("\".*?\"", "");
        // Remove numbers
        String noNumbers = noStrings.replaceAll("\\b\\d+\\b", "");
        // Remove operators (+, - etc) and commas and spaces
        String remain = noNumbers.replaceAll("[\\+\\-,\\s]", "");
        
        // If nothing remains, it was purely constants
        return remain.isEmpty();
    }
}
