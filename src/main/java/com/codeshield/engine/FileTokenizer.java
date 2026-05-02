package com.codeshield.engine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileTokenizer {

    /**
     * Reads a file and preprocesses it by removing comments and normalizing whitespace.
     * Retains line numbers (by leaving empty strings or mapped indices) to report vulnerabilities accurately.
     * Here, we'll return a list where the index corresponds to the line number (0-indexed).
     */
    public static List<String> tokenize(Path filePath) throws IOException {
        List<String> rawLines = Files.readAllLines(filePath);
        List<String> processedLines = new ArrayList<>(rawLines.size());

        boolean inBlockComment = false;

        for (String line : rawLines) {
            String processedLine = line;

            if (inBlockComment) {
                int endIdx = processedLine.indexOf("*/");
                if (endIdx != -1) {
                    inBlockComment = false;
                    processedLine = processedLine.substring(endIdx + 2);
                } else {
                    processedLines.add(""); // Maintain line number alignment
                    continue;
                }
            }

            // Check for block comments starting on this line
            while (processedLine.contains("/*")) {
                int startIdx = processedLine.indexOf("/*");
                int endIdx = processedLine.indexOf("*/", startIdx + 2);

                if (endIdx != -1) {
                    // Comment starts and ends on same line
                    processedLine = processedLine.substring(0, startIdx) + processedLine.substring(endIdx + 2);
                } else {
                    inBlockComment = true;
                    processedLine = processedLine.substring(0, startIdx);
                    break;
                }
            }

            // Remove inline comments
            int inlineIdx = processedLine.indexOf("//");
            if (inlineIdx != -1) {
                // A simplified check: ignores if inside quotes. (Assuming simple cases for academic level)
                // A true parser would check quote state.
                processedLine = processedLine.substring(0, inlineIdx);
            }

            // Normalize spaces
            processedLine = processedLine.trim().replaceAll("\\s+", " ");

            processedLines.add(processedLine);
        }

        return processedLines;
    }
}
