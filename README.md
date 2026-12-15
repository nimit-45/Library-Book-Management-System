# Library Book Management System

A Java-based desktop application developed using **Java Swing, JDBC and SQLite** to manage library book records through a graphical user interface.

The application provides essential book management operations, including adding, displaying, searching, updating and deleting records.

## Features

- **Add Books:** Insert new book records into the database.
- **View Books:** Display all available book records in a table.
- **Search Books:** Search books using title, author and category.
- **Update Books:** Modify the details of existing books.
- **Delete Books:** Remove book records with confirmation.
- **Input Validation:** Validate user input and handle invalid entries.
- **Data Persistence:** Store records permanently using an SQLite database.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core programming language |
| Java Swing | Graphical User Interface |
| JDBC | Database connectivity |
| SQLite | Database management |
| SQL | Database operations |
| VS Code | Development environment |

## Application Screenshots

### 1. Main Application Interface

![Main GUI](screenshots/main-gui.png)

### 2. Search Books

![Search Books](screenshots/search-books.png)

### 3. Add Book Functionality

![Add Book](screenshots/add-book.png)

## Project Structure

```text
Library-Book-Management-System/
│
├── lib/
│   └── sqlite-jdbc-3.54.1.0.jar
│
├── screenshots/
│   ├── main-gui.png
│   ├── search-books.png
│   └── add-book.png
│
├── sql/
│   └── schema.sql
│
├── src/
│   └── library/
│       ├── Book.java
│       ├── BookDAO.java
│       ├── DatabaseManager.java
│       └── LibraryApp.java
│
├── .gitignore
└── README.md
```

## Database Information

The application uses **SQLite** as its database.

- Database file: `library.db`
- Table name: `books`

The `books` table contains the following columns:

| Column | Description |
|---|---|
| book_id | Unique ID of each book (Auto-generated) |
| title | Title of the book |
| author | Name of the author |
| category | Category of the book |
| quantity | Available quantity |

The database and required table are initialized automatically when the application starts.

## How to Run the Project

### Prerequisites

- Java Development Kit (JDK)
- SQLite JDBC Driver (included in the `lib` folder)

### Steps

**1. Clone the repository**

```bash
git clone https://github.com/nimit-45/Library-Book-Management-System.git
```

**2. Open the project directory**

```bash
cd Library-Book-Management-System
```

**3. Compile the Java source files (Windows)**

```bash
javac -cp "lib/sqlite-jdbc-3.54.1.0.jar" -d out src/library/*.java
```

**4. Run the application**

```bash
java -cp "out;lib/sqlite-jdbc-3.54.1.0.jar" library.LibraryApp
```

The application will initialize the SQLite database automatically when launched.

## Object-Oriented Programming Concepts

The project demonstrates several Java OOP concepts:

- **Encapsulation:** Private data members with getters and setters in the `Book` class.
- **Constructors:** Constructor overloading and constructor chaining.
- **Inheritance:** The `LibraryApp` class extends `JFrame`.
- **Method Overriding:** Customization of table model behaviour.

The application also follows a separation of responsibilities through its model, database-access and GUI classes.

## Author

**Nimit Sharma**

B.Tech – Computer Science and Engineering

Government College of Engineering and Technology, Jammu