# ACTS_ATTENDANCE_SYSTEM
# 🎓 ACTS QR Code-Based Event Attendance Monitoring & Records Management System

<div align="center">

![Java](https://img.shields.io/badge/Java-26-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Swing](https://img.shields.io/badge/Java_Swing-GUI-007396?style=for-the-badge&logo=java&logoColor=white)
![FlatLaf](https://img.shields.io/badge/FlatLaf-3.7.2-4A90E2?style=for-the-badge)

**A comprehensive desktop application for tracking student attendance at school events using QR code technology.**

[Features](#-features) • [Tech Stack](#-tech-stack) • [Database](#-database-schema) • [Installation](#-installation) • [UI Design](#-ui-design)

</div>

---

## 📋 Overview

The **ACTS QR Code-Based Event Attendance Monitoring & Records Management System** is a Java desktop application designed for educational institutions to efficiently manage and monitor student attendance during school events. The system leverages QR code technology to streamline the check-in/check-out process, providing real-time attendance tracking and comprehensive record management.

### 🎯 Purpose

- Eliminate manual attendance logging errors
- Provide instant attendance verification via QR scanning
- Generate detailed attendance reports for events
- Maintain organized student and event databases
- Track login activities and system actions for security auditing

---

## ✨ Features

### 🔐 User Authentication & Management
| Feature | Description |
|---------|-------------|
| **Secure Login** | Username/password authentication with database validation |
| **User Registration** | Self-service account creation with duplicate username detection |
| **Login Logging** | Tracks both successful and failed login attempts |
| **Profile Management** | Support for user avatars and full name storage |

### 👨‍🎓 Student Management
| Feature | Description |
|---------|-------------|
| **Student Registry** | Complete student database with unique IDs |
| **QR Code Generation** | Individual QR payloads for each student |
| **Academic Organization** | Strand, Grade Level, and Section categorization |
| **Photo Storage** | BLOB storage for student profile images |

### 📅 Event Management
| Feature | Description |
|---------|-------------|
| **Event Scheduling** | Create events with start/end dates |
| **Time Windows** | Configurable time-in and time-out cutoff limits |
| **Multi-Event Support** | Track attendance across multiple simultaneous events |

### 📱 Attendance Tracking
| Feature | Description |
|---------|-------------|
| **QR Code Scanning** | Instant student identification via QR |
| **Time-In/Time-Out** | Separate timestamps for arrival and departure |
| **Status Tracking** | Configurable attendance status (Present, Late, Absent, etc.) |
| **Duplicate Prevention** | Unique constraint prevents duplicate scans per event |

### 📊 Audit & Logging
| Feature | Description |
|---------|-------------|
| **Action Logs** | Complete audit trail for account, event, and student actions |
| **Login History** | Track all login attempts with timestamps |
| **System Accountability** | Username-attributed logging for all operations |

---

## 🛠 Tech Stack

### Core Technologies
```
┌─────────────────────────────────────────────────────────────┐
│  Frontend          │  Java Swing + FlatLaf (Modern UI)      │
├────────────────────┼────────────────────────────────────────┤
│  Backend           │  Java 26 (JDK 26)                      │
├────────────────────┼────────────────────────────────────────┤
│  Database          │  MySQL 8.0+ / MariaDB (XAMPP)          │
├────────────────────┼────────────────────────────────────────┤
│  Build Tool        │  Apache Ant (NetBeans Project)         │
└────────────────────┴────────────────────────────────────────┘
```

### Dependencies

| Library | Version | Purpose |
|---------|---------|---------|
| **FlatLaf** | 3.7.2 | Modern, flat UI theme for Swing |
| **MySQL Connector/J** | 26.10.0 | JDBC driver for MySQL |
| **Webcam Capture** | 0.3.12 | Webcam integration for QR scanning |
| **ZXing (core)** | 3.5.1 | QR code encoding/decoding |
| **ZXing (javase)** | 3.5.1 | Java SE extensions for ZXing |
| **iTextPDF** | 5.5.13.3 | PDF report generation |
| **JCalendar** | 1.4 | Date picker components |
| **JGoodies Looks** | 2.4.1 | Additional look-and-feel options |
| **BridJ** | 0.7.0 | Native bindings (Webcam dependency) |
| **SLF4J** | 1.7.36 | Logging framework |

---

## 🗄 Database Schema

The system uses a **MySQL/MariaDB** database named `acts_attendance` with the following structure:

### Entity Relationship Overview

```
┌──────────────┐       ┌───────────────────┐       ┌──────────────┐
│    USERS     │       │     STUDENTS      │       │    EVENTS    │
├──────────────┤       ├───────────────────┤       ├──────────────┤
│ user_id (PK) │       │ student_id (PK)   │       │ event_id (PK)│
│ username     │       │ full_name         │       │ event_name   │
│ full_name    │       │ qr_content        │       │ start_date   │
│ password     │       │ strand            │       │ end_date     │
│ profile_image│       │ grade_level       │       │ time_in_limit│
│ created_at   │       │ section           │       │ time_out_limit│
└──────────────┘       │ profile_image     │       │ created_at   │
                       └─────────┬─────────┘       └──────┬───────┘
                                 │                        │
                                 │    ┌───────────────────┘
                                 │    │
                                 ▼    ▼
                       ┌─────────────────────────┐
                       │   ATTENDANCE_RECORDS    │
                       ├─────────────────────────┤
                       │ record_id (PK)          │
                       │ student_id (FK)         │
                       │ event_id (FK)           │
                       │ status                  │
                       │ time_in                 │
                       │ time_out                │
                       │ scanned_at              │
                       └─────────────────────────┘

┌──────────────────┐          ┌──────────────────┐
│   LOGIN_LOGS     │          │   ACTION_LOGS    │
├──────────────────┤          ├──────────────────┤
│ log_id (PK)      │          │ action_id (PK)   │
│ username         │          │ username         │
│ status           │          │ action_name      │
│ logged_at        │          │ details          │
└──────────────────┘          │ created_at       │
                              └──────────────────┘
```

### Default Credentials

| Username | Password | Role |
|----------|----------|------|
| `admin` | `admin1234` | Administrator |

> ⚠️ **Security Note:** Change the default password immediately after first login in production environments.

---

## 📁 Project Structure

```
kyldpr-acts_attendance_system/
│
├── README.md                          # Project documentation
├── Database_Structure.sql             # MySQL schema & seed data
│
└── ACTS_ATTENDACE_SYSTEM/
    └── Application/
        ├── build.xml                  # Ant build configuration
        ├── manifest.mf                # JAR manifest
        │
        ├── nbproject/                 # NetBeans project files
        │   ├── genfiles.properties
        │   ├── project.properties     # Build & dependency config
        │   ├── project.xml
        │   └── private/
        │       ├── config.properties
        │       ├── private.properties
        │       └── private.xml
        │
        └── src/
            └── application/
                ├── Application.java    # Main entry point
                ├── LoginFrame.java     # Authentication UI
                ├── DashboardFrame.java # Main dashboard (in development)
                ├── NewJFrame.java      # Template frame
                └── NewJFrame.form      # NetBeans form definition
```

---

## 🚀 Installation

### Prerequisites

- ✅ **Java JDK 26** or higher ([Download](https://jdk.java.net/))
- ✅ **NetBeans IDE** 20+ ([Download](https://netbeans.apache.org/))
- ✅ **XAMPP** or standalone MySQL/MariaDB ([Download](https://www.apachefriends.org/))
- ✅ Required JAR dependencies (listed in Tech Stack)

### Step-by-Step Setup

#### 1️⃣ Database Setup

```sql
-- Open phpMyAdmin or MySQL CLI
-- Import the database structure
SOURCE Database_Structure.sql;
```

Or via command line:
```bash
mysql -u root -p < Database_Structure.sql
```

#### 2️⃣ Configure Database Connection

Edit `LoginFrame.java` and update the database credentials:

```java
private static final String DB_HOST = "localhost";
private static final String DB_PORT = "3306";
private static final String DB_NAME = "acts_attendance";
private static final String DB_USER = "root";
private static final String DB_PASS = "";  // Update if you have a password
```

#### 3️⃣ Add JAR Dependencies

Place all required JAR files in the `dist/lib/` directory or configure paths in `nbproject/project.properties`:

```properties
# Example paths (update according to your system)
file.reference.flatlaf-3.7.2.jar=/path/to/flatlaf-3.7.2.jar
file.reference.mysql-connector-j-26.10.0.jar=/path/to/mysql-connector-j-26.10.0.jar
# ... add all other JARs
```

#### 4️⃣ Build & Run

**Via NetBeans:**
1. Open the project in NetBeans
2. Right-click → **Clean and Build**
3. Press **F6** or click **Run Project**

**Via Command Line:**
```bash
cd ACTS_ATTENDACE_SYSTEM/Application
ant clean build
java -jar dist/Application.jar
```

---

## 🎨 UI Design

### Design Philosophy

The application embraces a **modern, clean, and professional** aesthetic with the following principles:

| Principle | Implementation |
|-----------|----------------|
| **Flat Design** | FlatLaf theme eliminates clutter and improves readability |
| **Green Accent** | `#28A745` primary color representing growth and success |
| **Rounded Corners** | 22-32px arc radius for cards and fields |
| **Responsive Layout** | Dynamic sizing across all screen resolutions |
| **Circular Branding** | School logo with circular masking |
| **Glass-morphism** | Semi-transparent overlays on background images |

### Login Screen Components

```
╔══════════════════════════════════════════════════════════════════╗
║  ┌────────┐                                                      ║
║  │  🏫    │   ACTS QR Code-Based Event Attendance                 ║
║  │  LOGO  │   Monitoring & Records Management System              ║
║  └────────┘                                                      ║
║                                                                   ║
║         ┌─────────────────────────────────────────┐              ║
║         │                                         │              ║
║         │          Welcome Back!                  │              ║
║         │    Please login to your account         │              ║
║         │                                         │              ║
║         │  ┌───────────────────────────────────┐  │              ║
║         │  │ Username                          │  │              ║
║         │  └───────────────────────────────────┘  │              ║
║         │  ┌───────────────────────────────────┐  │              ║
║         │  │ ••••••••                          │  │              ║
║         │  └───────────────────────────────────┘  │              ║
║         │                                         │              ║
║         │  ☐ Show Password                        │              ║
║         │                                         │              ║
║         │  ┌───────────────────────────────────┐  │              ║
║         │  │            LOGIN                  │  │              ║
║         │  └───────────────────────────────────┘  │              ║
║         │                                         │              ║
║         │   Don't have an account?  Register      │              ║
║         │                                         │              ║
║         └─────────────────────────────────────────┘              ║
║                                                                   ║
╚══════════════════════════════════════════════════════════════════╝
```

### Color Palette

| Element | Color | Hex Code |
|---------|-------|----------|
| Primary Accent | 🟢 Green | `#28A745` |
| Accent Dark | 🟢 Dark Green | `#1C8434` |
| Text Primary | ⚫ Ink | `#1E1E1E` |
| Text Secondary | ⚫ Grey | `#5A5A5A` |
| Text Subtle | ⚫ Light Grey | `#6E6E6E` |
| Card Background | ⚪ White | `#FFFFFF` |
| Field Background | ⚪ Off-White | `#F8FAF8` |
| Border | ⚪ Light Green-Grey | `#CDD6CD` |

### Typography

| Usage | Font Family | Weight | Size Range |
|-------|-------------|--------|------------|
| Title Header | Georgia, DejaVu Serif | Bold | 22-38px |
| Headings | Poppins, Montserrat | Bold | 24-32px |
| Body Text | Segoe UI | Regular | 13-15px |
| Labels | Segoe UI | Bold | 14px |
| Buttons | Segoe UI | Bold | 17px |

### Interactive Elements

#### Animated Button
- **Scale Animation:** 0.94x on press with smooth interpolation
- **Ripple Effect:** Expanding white circle from center on click
- **Hover State:** Lighter shade on mouse-over
- **Shadow:** Subtle drop shadow for depth perception

#### Rounded Text Fields
- **Focus State:** Green 2px border with white background
- **Blur State:** Grey 1.2px border with off-white background
- **Password Toggle:** Show/hide password with checkbox

#### Card Transitions
- **Login/Register Toggle:** Smooth CardLayout switching
- **Form Reset:** Fields cleared on successful registration

### Responsive Breakpoints

| Screen Width | Logo Size | Title Size | Field Width | Padding |
|--------------|-----------|------------|-------------|---------|
| < 680px | 105px | 22px | 260px | 28px |
| < 960px | 155px | 27px | 340px | 48px |
| < 1280px | 155px | 32px | 480px | 72px |
| ≥ 1280px | 210px | 38px | 480px | 72px |

---

## 🔒 Security Features

| Feature | Implementation |
|---------|----------------|
| **Password Storage** | Plain text (⚠️ upgrade to BCrypt recommended) |
| **SQL Injection Prevention** | PreparedStatement for all queries |
| **Failed Login Logging** | All attempts logged with username and status |
| **Session Management** | Frame disposal on logout |
| **Error Handling** | User-friendly database error messages |

> ⚠️ **Important:** The current implementation stores passwords in plain text. For production use, implement password hashing (BCrypt, Argon2, etc.).

---

## 📈 System Workflow

### Attendance Scanning Flow

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│   Student    │     │   QR Code    │     │   Webcam     │
│  approaches  │────▶│   displayed  │────▶│   captures   │
│   scanner    │     │  on ID/Phone │     │    image     │
└──────────────┘     └──────────────┘     └──────┬───────┘
                                                  │
                                                  ▼
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│  Attendance  │     │  Validate    │     │   Decode     │
│   Recorded   │◀────│  Student &   │◀────│   QR Data    │
│  in Database │     │    Event     │     │              │
└──────────────┘     └──────────────┘     └──────────────┘
```

### Login Flow

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│   User       │     │   Validate   │     │   Query      │
│  enters      │────▶│   Input      │────▶│   Database   │
│ credentials  │     │  (non-empty) │     │  for User    │
└──────────────┘     └──────────────┘     └──────┬───────┘
                                                  │
                    ┌─────────────────────────────┼─────────────────────────────┐
                    │                             │                             │
                    ▼                             ▼                             ▼
            ┌──────────────┐             ┌──────────────┐             ┌──────────────┐
            │   Success    │             │   Failed     │             │   Failed     │
            │  Open        │             │  Log attempt │             │  Log attempt │
            │  Dashboard   │             │  Show error  │             │  Show error  │
            └──────────────┘             └──────────────┘             └──────────────┘
```

---

## 🧪 Testing Checklist

### Authentication Tests
- [ ] Login with valid credentials
- [ ] Login with invalid credentials (verify log entry)
- [ ] Login with empty fields (verify warning)
- [ ] Register new account
- [ ] Register with duplicate username
- [ ] Register with mismatched passwords
- [ ] Toggle password visibility

### Database Tests
- [ ] Connection with XAMPP running
- [ ] Connection with XAMPP stopped (verify error message)
- [ ] Verify login_logs table populated
- [ ] Verify action_logs table populated on registration

### UI Tests
- [ ] Resize window at various breakpoints
- [ ] Toggle between Login/Register cards
- [ ] Verify logo scaling
- [ ] Verify title text wrapping
- [ ] Test button animations

---

## 🔮 Future Enhancements

| Priority | Feature | Status |
|----------|---------|--------|
| 🔴 High | Dashboard implementation | 🚧 In Progress |
| 🔴 High | QR code generation for students | 📋 Planned |
| 🔴 High | Webcam-based QR scanning | 📋 Planned |
| 🟡 Medium | PDF attendance reports | 📋 Planned |
| 🟡 Medium | Student photo capture | 📋 Planned |
| 🟡 Medium | Password hashing (BCrypt) | 📋 Planned |
| 🟢 Low | Email notifications | 💡 Proposed |
| 🟢 Low | Multi-language support | 💡 Proposed |
| 🟢 Low | Cloud database sync | 💡 Proposed |

---

## 🤝 Contributing

Contributions are welcome! Please follow these guidelines:

1. **Fork** the repository
2. **Create** a feature branch (`git checkout -b feature/AmazingFeature`)
3. **Commit** your changes (`git commit -m 'Add AmazingFeature'`)
4. **Push** to the branch (`git push origin feature/AmazingFeature`)
5. **Open** a Pull Request

### Code Style
- Follow Java naming conventions
- Use meaningful variable names
- Add JavaDoc comments for public methods
- Keep methods under 50 lines when possible

---

## 📄 License

This project is developed for **ACTS (Asian College of Technology and Sciences)** . All rights reserved.

---

## 👥 Authors

**Development Team**
- System Architecture & Database Design
- UI/UX Implementation
- QR Code Integration

---

## 📞 Support

For issues, questions, or suggestions:

- 📧 Email: [support@acts.edu](mailto:support@acts.edu)
- 🐛 Issues: [GitHub Issues](https://github.com/your-repo/issues)
- 📖 Documentation: [Wiki](https://github.com/your-repo/wiki)

---

<div align="center">

**Made with ❤️ for ACTS**

![ACTS Logo](https://img.shields.io/badge/ACTS-Attendance_System-28A745?style=for-the-badge)

*Streamlining attendance, one scan at a time.*

</div>
