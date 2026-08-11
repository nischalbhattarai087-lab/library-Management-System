# Library Management System!

A feature-rich **Java Swing** desktop application for managing a library — built as a coursework project.

## Features

- 🔐 **Login Screen** — Animated gradient background, shake-on-error
- 📊 **Dashboard** — Live stat cards (Total Books, Issued, Available, Students)
- 📚 **Book Management** — Add, Update, Delete, Search books (real-time filter)
- 🎓 **Student Management** — Add, Update, Delete, Search students
- 🔄 **Issue / Return** — Issue books to students, track due dates, return with OVERDUE detection
- 📋 **Reports** — Full transaction history with filter modes and CSV export
- 💾 **CSV Persistence** — All data saved to `data/` folder automatically

## Tech Stack

- **Language**: Java (JDK 11+)
- **UI**: Java Swing (fully custom-rendered dark theme)
- **Storage**: CSV files (no database required)
- **Dependencies**: None — pure JDK

## How to Run

### Prerequisites
- Java JDK 11 or higher installed

### Compile
```powershell
# Windows PowerShell
$files = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
javac -d bin $files
```

### Run
```powershell
java -cp bin Main
```

Or simply **double-click `run.bat`** on Windows.

### Login
| Username | Password  |
|----------|-----------|
| `admin`  | `admin123` |

## Project Structure

```
src/
├── Main.java
├── model/
│   ├── Book.java
│   ├── Student.java
│   └── Transaction.java
├── storage/
│   └── StorageManager.java
└── ui/
    ├── LibraryMainFrame.java
    ├── theme/
    │   └── Theme.java
    ├── components/
    │   ├── ModernButton.java
    │   ├── ModernTextField.java
    │   ├── ModernPasswordField.java
    │   ├── ModernTable.java
    │   ├── ModernScrollPane.java
    │   └── ModernCard.java
    └── screens/
        ├── LoginScreen.java
        ├── DashboardScreen.java
        ├── BookManagementScreen.java
        ├── StudentManagementScreen.java
        ├── IssueReturnScreen.java
        └── ReportScreen.java
```

## Screenshots

> Login → Dashboard → Book/Student Management → Issue/Return → Reports

---

Made with ❤️ using Java Swing
