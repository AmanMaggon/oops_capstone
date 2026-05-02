package com.codeshield.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ScanReport {
    private LocalDateTime scanTime;
    private int totalFilesScanned;
    private List<ScanResult> results;

    public ScanReport() {
        this.scanTime = LocalDateTime.now();
        this.results = new ArrayList<>();
    }

    public void addResult(ScanResult result) {
        this.results.add(result);
    }

    public List<ScanResult> getResults() {
        return results;
    }

    public LocalDateTime getScanTime() {
        return scanTime;
    }

    public int getTotalFilesScanned() {
        return totalFilesScanned;
    }

    public void setTotalFilesScanned(int totalFilesScanned) {
        this.totalFilesScanned = totalFilesScanned;
    }

    public int getTotalFindings() {
        return results.size();
    }
}
