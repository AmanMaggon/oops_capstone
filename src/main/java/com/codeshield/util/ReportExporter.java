package com.codeshield.util;

import com.codeshield.model.ScanReport;
import com.codeshield.model.ScanResult;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class ReportExporter {

    public static void exportToCSV(ScanReport report, String exportPath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(exportPath))) {
            writer.write("File,Line,Severity,Rule,Description,Suggestion,Variable,Source,Sink\n");

            for (ScanResult result : report.getResults()) {
                writer.write(String.format("\"%s\",%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                        escapeCsv(result.getFilePath()),
                        result.getLineNumber(),
                        result.getSeverity().name(),
                        escapeCsv(result.getRuleName()),
                        escapeCsv(result.getDescription()),
                        escapeCsv(result.getSuggestion()),
                        escapeCsv(result.getVariable() != null ? result.getVariable() : ""),
                        escapeCsv(result.getSource() != null ? result.getSource() : ""),
                        escapeCsv(result.getSink() != null ? result.getSink() : "")
                ));
            }
        }
    }

    private static String escapeCsv(String val) {
        if (val == null) return "";
        return val.replace("\"", "\"\"");
    }
}
