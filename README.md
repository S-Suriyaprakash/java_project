# StockWise — Inventory Management System

A beginner-friendly but portfolio-ready **Java 17 desktop application** for managing a small shop's inventory. It uses a graphical interface (Java Swing) and stores data locally in SQLite.

## Features

- Add, edit and delete products
- Search products by name or category
- View all products or filter low-stock products
- Dashboard with product count, total units, inventory value and low-stock count
- Automatic low-stock status based on each product's reorder level
- Export the currently displayed products to CSV (opens in Excel and similar spreadsheet apps)
- Persistent local database — products remain available after closing the application
- Input validation and clear error messages

## Technology

- Java 17
- Java Swing (desktop GUI)
- JDBC + SQLite
- Maven dependency management
- JUnit 5 tests
- OOP, encapsulation, layered architecture, collections, Stream API, lambda expressions, exception handling, file I/O and SQL CRUD operations

## Run in an IDE — no terminal required

1. Install a JDK 17 (or newer) and an IDE such as IntelliJ IDEA, Eclipse or VS Code with Java support.
2. Extract this ZIP file.
3. In the IDE, choose **Open** and select the extracted `java_project` folder (the folder containing `pom.xml`).
4. Allow the IDE to load the Maven project and download its dependencies.
5. Open `src/main/java/com/suriyaprakash/inventory/app/InventoryApplication.java`.
6. Click the green **Run** icon beside `main`.
7. The StockWise window opens. The SQLite database file `inventory.db` is created automatically in the application's working directory.

No command-prompt interaction is needed to use the application.

## Project structure

```text
java_project/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    ├── main/java/com/suriyaprakash/inventory/
    │   ├── app/       # Application entry point
    │   ├── dao/       # JDBC data access and SQL queries
    │   ├── db/        # SQLite connection and schema initialization
    │   ├── model/     # Product domain model
    │   ├── service/   # Business rules, validation and Stream API
    │   ├── ui/        # Swing screens and product form
    │   └── util/      # CSV export utility
    └── test/java/     # JUnit validation tests
```

## How the application is designed

The UI does not execute SQL directly. `MainFrame` calls `ProductService`, which validates business input and delegates persistence to `ProductDao`. `ProductDao` uses JDBC prepared statements to communicate with SQLite. This separation keeps the code easier to test, maintain and extend.

## Suggested GitHub repository description

`A Java 17 desktop inventory management system built with Swing, JDBC and SQLite. Includes product CRUD, search, low-stock monitoring, dashboard metrics and CSV export.`

## Skills demonstrated in an interview

1. **OOP:** Product model, encapsulated fields, constructors and methods.
2. **Collections:** `List<Product>` for retrieving and displaying records.
3. **Stream API:** filtering, mapping and reducing product data for search, low-stock lists and dashboard totals.
4. **JDBC:** connections, prepared statements, result sets and CRUD operations.
5. **Exception handling:** SQL, validation and file-export errors are handled at appropriate layers.
6. **Swing:** event-driven desktop UI, dialogs, tables, layouts and user input.
7. **File handling:** CSV export with UTF-8 output and correct quoting.
8. **Testing:** JUnit tests for service-layer validation.

## Notes

- The database is local to the machine. Do not commit `inventory.db`; it is excluded by `.gitignore`.
- Maven dependencies are declared in `pom.xml` and are downloaded by the IDE during project import.
- This project is a learning/portfolio application, not a production inventory or accounting system.
