# 📚 Distributed Attendance Management System using Java RMI

A distributed attendance management system developed using **Java RMI**, **Swing**, and **Multithreading** for the **Parallel Processing and Distributed Systems** course.

This application allows multiple faculty members to remotely update and retrieve student attendance records through a centralized RMI server.

---

## 🚀 Features

- ✅ Mark student attendance (Present / Absent)
- ✅ Retrieve attendance history
- ✅ Calculate attendance percentage
- ✅ View all student attendance records
- ✅ Multiple clients can connect simultaneously
- ✅ Shared server-side in-memory database
- ✅ Thread-safe implementation using `ConcurrentHashMap`
- ✅ User-friendly Java Swing GUI
- ✅ Java RMI based client-server communication

---

# 🏗 Project Architecture

```
                CLIENT SIDE

 AttendanceClient.java
          │
          ▼
   AttendanceGUI.java
          │
          │ Remote Method Calls (Java RMI)
          ▼

================ NETWORK ================

          ▲
          │

 AttendanceServer.java
          │
          ▼
 AttendanceServiceImpl.java
          │
          ▼
 AttendanceDatabase.java
          │
          ▼
 StudentAttendance.java

               SERVER SIDE
```

---

# 📁 Project Structure

```
DistributedAttendanceSystem/
│
├── src/
│   ├── client/
│   │   ├── AttendanceClient.java
│   │   └── AttendanceGUI.java
│   │
│   ├── common/
│   │   ├── AttendanceService.java
│   │   └── StudentAttendance.java
│   │
│   └── server/
│       ├── AttendanceDatabase.java
│       ├── AttendanceServer.java
│       └── AttendanceServiceImpl.java
│
├── build.xml
├── manifest.mf
├── README.md
└── nbproject/
```

---

# 🛠 Technologies Used

- Java 17
- Java RMI
- Java Swing
- ConcurrentHashMap
- Multithreading
- Apache NetBeans

---

# ⚙️ How It Works

1. The server starts the RMI Registry.
2. The Attendance Service is registered.
3. Clients connect using Java RMI.
4. Faculty members mark attendance remotely.
5. Attendance records are stored in a shared thread-safe in-memory database.
6. All connected clients access the same attendance records.

---

# 📌 Remote Methods

| Method | Description |
|----------|------------|
| `markAttendance()` | Marks attendance as Present or Absent |
| `getAttendance()` | Returns attendance details |
| `getAttendancePercentage()` | Calculates attendance percentage |
| `getAllStudents()` | Returns all attendance records |

---

# 🧠 Multithreading

The project uses Java's multithreading capabilities to handle multiple client requests simultaneously.

Thread safety is ensured using:

- `ConcurrentHashMap`
- Synchronized methods
- Java RMI's concurrent request handling

---

# 🗄 Shared Data Structure

Attendance records are stored using

```java
ConcurrentHashMap<String, StudentAttendance>
```

where

- **Key** → Student ID
- **Value** → StudentAttendance object

---

# 🖥 GUI Features

- Student ID input
- Present / Absent selection
- Mark Attendance
- Get Attendance
- Get Percentage
- Show All Students
- Output panel
- Status messages

---

# ▶️ Running the Project

## 1. Clone the Repository

```bash
git clone https://github.com/0xMehedi/DistributedAttendanceSystem.git
```

---

## 2. Open in Apache NetBeans

```
File
    ↓
Open Project
```

Select the project folder.

---

## 3. Build

```
Shift + F11
```

---

## 4. Run the Server

```
server
    ↓
AttendanceServer.java
    ↓
Run File (Shift + F6)
```

Expected output:

```
Server Started Successfully...
```

---

## 5. Run the Client

```
client
    ↓
AttendanceClient.java
    ↓
Run File (Shift + F6)
```

The Swing GUI will open.

---

## 6. Multiple Clients

Run `AttendanceClient.java` multiple times to simulate multiple faculty members connected to the same server.

---

# 📷 Screenshots

## Server

> Add screenshot here

---

## Client GUI

> Add screenshot here

---

## Attendance Record

> Add screenshot here

---

## Multiple Clients

> Add screenshot here

---

# 🎯 Learning Outcomes

This project demonstrates:

- Distributed Computing
- Java RMI
- Client-Server Architecture
- Multithreading
- Thread Synchronization
- Shared Memory Concepts
- GUI Development using Swing
- Object-Oriented Programming

---

# 📖 Future Improvements

- Database integration (MySQL/PostgreSQL)
- User authentication
- Faculty login system
- Student management
- Attendance reports
- Export to PDF/Excel
- Cloud deployment

---

# 👨‍💻 Author

**Mehedi Hasan**

Department of Computer Science & Engineering

Parallel Processing and Distributed Systems Project

---

# 📄 License

This project was developed for educational purposes as part of a university course.