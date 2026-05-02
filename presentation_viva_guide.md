# CodeShield: Presentation & Viva Guide

This guide is designed to help you present your capstone project professionally and answer viva questions like a top-tier computer science student.

---

## Part 1: Presentation Slide Structure

Aim for 8-10 slides. Keep text minimal on the slides; use them as talking points while you explain the concepts.

### Slide 1: Title Slide
* **Project Title:** CodeShield – Static Security Analyzer for Java
* **Subtitle:** An Automated Source Code Vulnerability Detection System
* **Your Name & Roll Number**
* **Guide/Mentor Name**

### Slide 2: Problem Statement
* **The Problem:** Software vulnerabilities (like SQL Injections and Hardcoded Passwords) are often discovered too late in the software development lifecycle (SDLC), leading to data breaches and high fixing costs.
* **The Need:** Developers need a fast, local, and automated way to detect insecure coding patterns *before* the code is compiled or deployed.

### Slide 3: Proposed Solution & Enterprise Features
* **CodeShield:** A standalone Desktop GUI application that scans Java source code.
* **Enterprise Features:**
  * **Secure Authentication:** SQLite-backed login system.
  * **Real-time Monitoring:** Multithreaded background daemon using `WatchService` to auto-scan files on save.
  * **Historical Analytics:** Persistent tracking of previous scans stored in the database.
  * **Dual Engine:** Uses Regex Pattern Matching for static flaws and Taint Analysis for data-flow flaws.

### Slide 4: System Architecture (Very Important)
* *Tip: Create a simple block diagram for this slide.*
* **UI Layer (Swing):** Dashboard, Code Viewer, Rule Editor.
* **Engine Layer:** 
  * `FileTokenizer` (cleans code and strips comments).
  * `PatternMatcher` (checks regex).
  * `SourceSinkMatcher` (traces variable flow).
* **Database Layer (JDBC & SQLite):** Stores Scan History and Vulnerability Rules.

### Slide 5: Core Algorithm - Taint Analysis
* Explain how the engine works with an example.
* **Source:** Where malicious input enters (e.g., `Scanner.nextLine()`).
* **Propagation:** How the input travels (e.g., `String query = "SELECT " + input;`).
* **Sink:** Where the input is executed dangerously (e.g., `stmt.executeQuery(query)`).
* CodeShield tracks this flow mathematically inside a single method.

### Slide 6: Technologies Used
* **Language:** Java (Core Java, Object-Oriented Programming)
* **GUI Framework:** Java Swing
* **Database:** SQLite with JDBC
* **Build Tool:** Custom script/Maven
* *Note: Highlight that NO external heavy parsing frameworks were used. The logic was built from scratch.*

### Slide 7: Live Demonstration (The Demo)
* *Switch from the presentation to the actual CodeShield application here.*
* **Step 1:** Show the `VulnerableApp.java` code.
* **Step 2:** Scan the file and show the Findings Table.
* **Step 3:** Click a finding and explain the Source, Tainted Variable, and Sink in the details panel.
* **Step 4:** Switch to the **Scan History** tab to show persistent tracking.
* **Step 5:** Finally, click **Start Background Monitor**, select a folder, and explain how the background thread is now watching for file changes.

### Slide 8: Future Scope & Conclusion
* **Future Scope:** 
  * Expanding to inter-method analysis (tracking variables across different functions).
  * Support for other languages like Python or C++.
  * IDE Plugin integration (e.g., VSCode or IntelliJ).
* **Conclusion:** CodeShield successfully demonstrates how early detection mechanisms can be built locally using strict OOP principles and custom algorithms.

---

## Part 2: Viva Preparation (How to answer like a Topper)

When answering, be confident, use technical terminology correctly, and always relate the concept back to *why* you did it in your project.

### 1. Basic / Architecture Questions

> **Q: Why did you choose Desktop/Swing instead of a Web App?**
> **Topper Answer:** "Static analyzers need direct access to the local filesystem to scan source code securely without uploading proprietary code to a cloud server. A local desktop application ensures that the developer's source code never leaves their machine, ensuring maximum data privacy."

> **Q: What is the difference between SAST and DAST?**
> **Topper Answer:** "SAST (Static Application Security Testing) is white-box testing; it analyzes the raw source code without executing it, which is exactly what CodeShield does. DAST (Dynamic Application Security Testing) is black-box testing; it runs the application and tries to hack it from the outside. SAST finds the exact line of code causing the issue; DAST only finds the resulting vulnerability."

> **Q: Why did you use SQLite?**
> **Topper Answer:** "I wanted CodeShield to be a portable, zero-configuration application. SQLite is an embedded database that runs within the application's memory space and saves to a local file. Using MySQL would force the user to install a database server, which defeats the purpose of a lightweight, standalone desktop tool."

### 2. Core Logic Questions (The Engine)

> **Q: How does your tool ignore comments in the code?**
> **Topper Answer:** "I built a custom `FileTokenizer` that acts as a pre-processor. Before the code is scanned, it reads the file line-by-line and uses state-tracking to remove inline (`//`) and block (`/* */`) comments. Crucially, instead of deleting the lines entirely, it replaces them with empty strings to maintain the exact line numbers, ensuring the UI highlights the correct line when a vulnerability is found."

> **Q: Explain how your Source-Sink Matcher works.**
> **Topper Answer:** "It uses a technique called Taint Analysis. First, it identifies 'Sources', which are methods that take user input, like `Scanner.nextLine()`. If a variable receives this input, I flag it as 'Tainted' and store it in a `HashSet`. As the code executes line-by-line, if the tainted variable is assigned to a new variable, the new variable is also added to the tainted set. Finally, it checks 'Sinks'—dangerous methods like `executeQuery()`. If the argument passed to a sink contains a tainted variable, a vulnerability is reported."

> **Q: What happens if a Sink is called, but with a hardcoded constant string?**
> **Topper Answer:** "My algorithm accounts for that. Before checking the tainted variables, it strips out string literals (anything inside quotes) and numbers. If the remaining argument is empty, it means the developer passed a purely constant value, and the engine safely ignores it to prevent false positives."

### 3. Advanced / Critical Thinking Questions

> **Q: Does your tool use an AST (Abstract Syntax Tree)?**
> **Topper Answer:** "No, it uses text tokenization, regular expressions, and localized state-tracking. Building a full AST compiler for Java is incredibly heavy and requires libraries like Eclipse JDT. For a capstone project, I specifically chose to build the scanning logic from scratch using Core Java string manipulation to demonstrate my understanding of algorithms and data structures, rather than just plugging in a pre-built parsing library."

> **Q: What are the limitations of your project? (Be honest, faculties love self-awareness)**
> **Topper Answer:** "The primary limitation is that the Source-Sink matcher currently performs 'Intra-method' analysis. It can perfectly track a variable inside a single function. However, if a tainted variable is passed as an argument to an entirely different function in another file, it loses track. Achieving 'Inter-method' analysis would require building a complex Control Flow Graph across the entire project, which is a great future scope."

> **Q: Is this just an Input/Output program?**
> **Topper Answer:** "Not at all. While the core action is scanning a file, the system is a full MVC desktop application. It integrates an embedded relational database via JDBC to persistently manage rules and scan history, uses the DAO design pattern for data access, and utilizes event-driven programming in Java Swing for the GUI. The scanning engine itself is an implementation of a state-tracking taint propagation algorithm, which goes far beyond a simple linear I/O script."
