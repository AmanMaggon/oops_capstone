package com.codeshield.engine;

import com.codeshield.db.ScanHistoryDAO;
import com.codeshield.model.ScanReport;
import com.codeshield.ui.MainFrame;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.*;

public class DirectoryWatcher implements Runnable {

    private final Path dirPath;
    private final CodeScanner scanner;
    private final ScanHistoryDAO historyDAO;
    private final MainFrame mainFrame;
    private volatile boolean running = true;

    public DirectoryWatcher(Path dirPath, CodeScanner scanner, ScanHistoryDAO historyDAO, MainFrame mainFrame) {
        this.dirPath = dirPath;
        this.scanner = scanner;
        this.historyDAO = historyDAO;
        this.mainFrame = mainFrame;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        try (WatchService watchService = FileSystems.getDefault().newWatchService()) {
            dirPath.register(watchService, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_MODIFY);
            System.out.println("Background Watcher started for: " + dirPath);

            while (running) {
                WatchKey key;
                try {
                    // Poll with timeout so it can exit if stopped
                    key = watchService.poll(1, java.util.concurrent.TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    return;
                }

                if (key != null) {
                    for (WatchEvent<?> event : key.pollEvents()) {
                        WatchEvent.Kind<?> kind = event.kind();
                        if (kind == StandardWatchEventKinds.OVERFLOW) continue;

                        WatchEvent<Path> ev = (WatchEvent<Path>) event;
                        Path filename = ev.context();
                        Path child = dirPath.resolve(filename);

                        if (child.toString().endsWith(".java")) {
                            System.out.println("New/Modified Java file detected: " + child);
                            
                            // Wait briefly to ensure file writing is completely finished by OS
                            try { Thread.sleep(500); } catch (InterruptedException ignored) {}

                            // Perform Scan in Background
                            ScanReport report = scanner.scanFile(child.toString());
                            if (report.getTotalFindings() > 0) {
                                historyDAO.saveReport(report);
                                
                                // Notify UI
                                SwingUtilities.invokeLater(() -> {
                                    mainFrame.onBackgroundScanComplete(report, child.getFileName().toString());
                                });
                            }
                        }
                    }
                    boolean valid = key.reset();
                    if (!valid) {
                        break;
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
