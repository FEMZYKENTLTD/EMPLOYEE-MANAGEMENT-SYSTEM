# 🧑‍💼 femzyk — Employee Management System

A modern, feature-rich desktop application for managing employee data, built with **Java**, **JavaFX**, and **SQLite** — demonstrating the **Function Interface**, **Stream API**, and persistent local storage.

![Made with Java](https://img.shields.io/badge/Made%20with-Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/UI-JavaFX%2017-0078D4?style=for-the-badge&logo=java&logoColor=white)
![SQLite](https://img.shields.io/badge/Database-SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Platform](https://img.shields.io/badge/Platform-Windows%20%7C%20Mac%20%7C%20Linux-blue?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Production%20Ready-success?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)
![Release](https://img.shields.io/github/v/release/FEMZYKENTLTD/EMPLOYEE-MANAGEMENT-SYSTEM?style=for-the-badge&color=4caf50&label=Latest%20Release)

---

## ⚡ Quick Start — Just Want to Run It?

**No installation needed. Just Java.**

1. Go to [**Releases**](../../releases/latest) and download **`femzyk-v1.0.0.jar`**
2. Open a terminal and run:

```bash
java -jar femzyk-v1.0.0.jar
```

> ✅ Requires **Java 11 or higher** — [Download Java](https://adoptium.net/)
> 💾 Your data is automatically saved to `~/.femzyk/employees.db` and persists across restarts.

---

## 📸 Screenshots

> Check the `screenshots/` folder for interface previews.

---

## 🎯 About The Project

**femzyk Employee Management System** is a production-ready desktop application built as part of the **CS 1102 — Programming 1** course at **University of the People (Unit 8)**. It demonstrates advanced Java concepts through a real-world, interactive GUI.

The application showcases enterprise-grade patterns including:

- 💾 **SQLite Persistence** — Data survives application restarts, stored at `~/.femzyk/employees.db`
- ✏️ **Full CRUD** — Create, Read, Update, and Delete employee records
- ⚡ **Stream API** — Functional data processing with lazy evaluation
- 🔧 **Function Interface** — `Function<Employee, String>` with `andThen()` composition
- 🔍 **Smart Age Filter** — Toggle between `>`, `<`, and `=` with a live slider
- 🎨 **Dark-themed GUI** — Modern JavaFX interface with smooth hover effects

---

## ✨ Features

### 🗂️ Core CRUD Operations
- ✅ **Add** — Dialog form with full input validation
- ✅ **Edit** — Update any field; double-click a row to open instantly
- ✅ **Delete** — Confirmation prompt before removal
- ✅ **Persistent Storage** — SQLite database auto-created on first launch

### 🌊 Stream API Demonstrations
- 🔍 **Age Filter** — `stream().filter()` with `Predicate<Employee>`
- 🔗 **Function Interface** — `Function<Employee, String>` via `stream().map()`
- 💰 **Average Salary** — `Collectors.averagingDouble()`
- 📊 **Salary Statistics** — `mapToDouble().summaryStatistics()`
- 🏢 **Group by Department** — `Collectors.groupingBy()`
- 🏆 **Top Earner** — `Stream.max()` + `Optional.ifPresent()`
- 🔄 **andThen() Chain** — Composed `Function` pipeline

### 🎛️ Smart Age Filter
| Mode | Symbol | Color | Behaviour |
|------|--------|-------|-----------|
| Greater Than | `>` | 🟠 Orange | Employees older than threshold |
| Less Than | `<` | 🔵 Blue | Employees younger than threshold |
| Equal To | `=` | 🟢 Green | Employees exactly at threshold age |

> Click the operator button to cycle through all three modes. The slider updates the threshold in real time.

### 🛡️ Validation & Safety
- ✓ Name and Department cannot be empty
- ✓ Age must be between 16 and 100
- ✓ Salary cannot be negative
- ✓ Type mismatch caught with user-friendly alerts
- ✓ Delete confirmation dialog prevents accidental removal

### 🎨 UI/UX Excellence
- 🌙 Modern dark theme (`#1a1a2e` / `#16213e` palette)
- 🌈 Color-coded CRUD and stream buttons
- 💫 Hover effects on all interactive elements
- 📟 Live Stream Output Console (bottom-right panel)
- 📊 Live stats bar (count + average salary)
- 🖱️ Double-click any row to edit instantly

---

## 🛠️ Tech Stack

### Backend / Logic
| Technology | Version | Purpose |
|---|---|---|
| **Java** | 11+ | Core language |
| **JavaFX** | 17.0.2 | Desktop GUI framework |
| **SQLite JDBC** | 3.45.1.0 | Local database driver |

### Build & Distribution
| Tool | Version | Purpose |
|---|---|---|
| **Apache Maven** | 3.6+ | Build & dependency management |
| **maven-shade-plugin** | 3.4.1 | Fat JAR packaging |
| **javafx-maven-plugin** | 0.0.8 | Run via `mvn javafx:run` |
| **GitHub Actions** | — | Auto-release on tag push |

---

## 📁 Project Structure

```
femzyk/
│
├── 📄 pom.xml                        # Maven build + dependencies
├── 📄 README.md                      # This file
├── 📄 .gitignore                     # Git ignore rules
│
├── 📁 .github/
│   └── workflows/
│       └── release.yml               # Auto-release CI/CD pipeline
│
└── 📁 src/main/java/com/femzyk/
    ├── 📄 Launcher.java              # Entry point (fixes java -jar for JavaFX)
    ├── 📄 EmployeeApp.java           # Main JavaFX Application + all Stream ops
    ├── 📄 Employee.java              # Model with JavaFX Properties for binding
    └── 📄 DatabaseManager.java       # SQLite CRUD layer (singleton)
```

---

## 🚀 Getting Started

### Prerequisites

- **Java 11+** — [Download OpenJDK](https://adoptium.net/)
- **Apache Maven 3.6+** — [Download Maven](https://maven.apache.org/download.cgi)

### Verify Installation

```bash
java -version    # openjdk 11 or higher
mvn -version     # Apache Maven 3.6+
```

---

## 💻 Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/FEMZYKENTLTD/EMPLOYEE-MANAGEMENT-SYSTEM.git
cd EMPLOYEE-MANAGEMENT-SYSTEM
```

### 2. Build

```bash
mvn clean package
```

### 3. Run

```bash
# Option A — Direct JAR (recommended for distribution)
java -jar target/femzyk-1.0.0.jar

# Option B — via Maven (recommended during development)
mvn javafx:run
```

> 💡 On first launch, the app creates `~/.femzyk/employees.db` and seeds 10 default employees automatically.

---

## 🏗️ Building a Release

This project uses **GitHub Actions** to automatically build and publish a release whenever a version tag is pushed.

```bash
# Tag a new version and push — Actions does the rest
git tag v1.1.0
git push origin v1.1.0
```

GitHub Actions will automatically:
1. ✅ Compile the project with Maven
2. ✅ Package everything into a fat JAR (JavaFX + SQLite bundled)
3. ✅ Rename it `femzyk-v1.1.0.jar`
4. ✅ Publish it as a **GitHub Release** with a download link

> View all releases: [github.com/FEMZYKENTLTD/EMPLOYEE-MANAGEMENT-SYSTEM/releases](../../releases)

---

## 📖 Usage Guide

### Adding an Employee
1. Click **`+ Add`** in the table toolbar
2. Fill in Name, Age, Department, and Salary
3. Click **`Save`** — record is instantly persisted to SQLite

### Editing an Employee
- Select a row → click **`Edit`**, OR
- **Double-click** any row to open the edit dialog
- Update fields → click **`Update`**

### Deleting an Employee
1. Select a row → click **`Delete`**
2. Confirm the dialog — record is permanently removed from SQLite

### Using the Age Filter
1. Click the **operator button** (`>` / `<` / `=`) to choose your comparison
2. Drag the **slider** to set the age threshold
3. Click **`Apply Age Filter`** to filter the table

### Stream Operations
Click any button in the **Stream API Operations** panel to run that operation — results appear instantly in the **Stream Output Console**.

---

## 🗄️ Data Persistence

| Detail | Value |
|---|---|
| **Database type** | SQLite (embedded, no server required) |
| **File location (Windows)** | `C:\Users\<you>\.femzyk\employees.db` |
| **File location (Mac/Linux)** | `~/.femzyk/employees.db` |
| **Auto-seeded** | Yes — 10 default employees on first launch |
| **Survives restarts** | ✅ Yes |
| **In the git repo** | ❌ No (listed in `.gitignore`) |

---

## 🗺️ Roadmap

- [ ] Export to CSV / Excel
- [ ] Search / filter by name or department
- [ ] Sort columns in the table
- [ ] Salary range filter
- [ ] Dark / Light theme toggle
- [ ] Profile picture support
- [ ] Backup & restore database
- [ ] Multi-language support

---

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repo
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📝 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Author

**Olufemi Keripe** *(a.k.a femzyk)*

- 🎓 CS Student — University of the People
- 💼 Aspiring Full-Stack Developer
- 🌍 Lagos, Nigeria 🇳🇬
- 📧 [femzykenterprises@gmail.com](mailto:femzykenterprises@gmail.com)
- 🐙 [GitHub](https://github.com/FEMZYKENTLTD)

---

## 🙏 Acknowledgments

- **[OpenJFX](https://openjfx.io/)** — Modern JavaFX toolkit
- **[Xerial SQLite JDBC](https://github.com/xerial/sqlite-jdbc)** — Lightweight embedded database
- **[University of the People](https://www.uopeople.edu/)** — CS 1102 curriculum
- **David J. Eck** — *Introduction to Programming Using Java* (CC 4.0)

---

## ⭐ Show Your Support

If you found this project useful or learned something from it, please give it a ⭐ on GitHub!

<div align="center">

**Built with ❤️ in Lagos, Nigeria using Java + JavaFX + SQLite**

[🐛 Report Bug](../../issues) · [✨ Request Feature](../../issues) · [📖 Documentation](../../wiki)

</div>
