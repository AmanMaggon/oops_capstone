# CodeShield – Static Code Security Analyzer

CodeShield is a lightweight, zero-setup static application security testing (SAST) tool built entirely in Java. It is designed to scan Java source code files and detect common security vulnerabilities (like SQL Injections, Command Injections, and Hardcoded Passwords) by analyzing the data flow from untrusted inputs (Sources) to dangerous execution points (Sinks).

## Core Features

- **Source-to-Sink Data Flow Analysis**: CodeShield tracks variables from user input (e.g., `scanner.nextLine()`) to dangerous functions (e.g., `executeQuery()`).
- **Regex Pattern Matching**: Detects simpler, single-line vulnerabilities like empty catch blocks and hardcoded passwords.
- **Zero-Setup Database**: Uses an embedded **SQLite** database (`codeshield.db`) to store vulnerability rules and scan history locally, requiring no external server configuration.
- **Modern UI**: Built with Java Swing and styled elegantly using **FlatLaf**.
- **Report Generation**: Export scan findings instantly to CSV formats for review.

## Architecture

The application is modularized into several core packages:
- **`engine/`**: The brain of the scanner. Contains `SourceSinkMatcher`, `PatternMatcher`, and the overarching `CodeScanner`.
- **`ui/`**: Clean, modern Swing interfaces containing the `MainFrame`, `CodeViewerPanel`, `FindingsPanel`, and `DashboardPanel`.
- **`db/`**: Handles local SQLite persistence using Data Access Objects (`RuleDAO`, `ScanHistoryDAO`).

## How to Run (Windows)

CodeShield is entirely self-contained. 

1. Clone or download the repository.
2. Double-click **`run.bat`**.

That's it! 
*Note: The `build.bat` script automatically downloads the necessary `sqlite-jdbc` and `flatlaf` dependencies into the `/lib` folder if they are not already present, and compiles the code into the `/bin` folder.*

## Built With
- **Java** (Core Language)
- **Java Swing** (UI Framework)
- **FlatLaf** (UI Theming)
- **SQLite** (Embedded Database)
