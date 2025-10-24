# File Organizer

A simple and elegant desktop application to automatically organize files in a directory into categorized folders.

## Features

- **Automatic Categorization**: Sorts files into predefined categories:
  - Images (`.jpg`, `.png`, `.gif`, etc.)
  - Videos (`.mp4`, `.mkv`, `.mov`, etc.)
  - Music (`.mp3`, `.wav`, `.flac`, etc.)
  - Documents (`.pdf`, `.docx`, `.txt`, etc.)
  - Archives (`.zip`, `.rar`, `.7z`, etc.)
  - Executables (`.exe`, `.msi`, `.jar`, etc.)
  - Disk Images (`.iso`)
  - Others (for any uncategorized files)
- **Modern UI**: A clean, dark-themed user interface built with Java Swing and the FlatLaf look and feel.
- **User-Friendly**: Simple controls with a folder selector, progress bar, and a real-time log.
- **One-Click Launcher**: Includes a batch script to compile and run the application without needing an IDE.

## Tech Stack

- **Frontend**: Java Swing
- **Backend**: Python 3
- **UI Library**: [FlatLaf](https://www.formdev.com/flatlaf/) (for the modern dark theme)
- **Integration**: Java `ProcessBuilder` to execute the Python script.
- **Launcher**: Windows Batch Script (`.bat`)

## How to Run

### Prerequisites

- **Java**: Make sure you have Java Development Kit (JDK) installed and configured in your system's PATH.
- **Python**: Make sure you have Python installed and configured in your system's PATH.

### Steps

1. **Prepare Files**: Place the files you want to organize into the included `test` directory, or any other directory of your choice.

2. **Launch the App**: Double-click the `run.bat` file. This will compile the Java source code and launch the application.

3. **Select Directory**: In the application, click the **"Browse..."** button and select the directory containing the files you want to organize (e.g., the `test` folder).

4. **Organize**: Click the **"Organize Files"** button. The application will move the files into their respective category folders, showing the progress in the log area.

