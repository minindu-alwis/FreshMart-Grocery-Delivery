# FreshMart Grocery Delivery System

CI6115 Programming III – Patterns and Algorithms, Coursework 2.
Student: Minindu Alwis (K2703093). Every class name is prefixed with `K2703093_`.

A JavaFX desktop application for an online grocery delivery company. Customers register, browse and search
products, place delivery orders, follow their orders and view invoices. Administrators manage products, stock
and the order lifecycle.

## Design patterns

| Pattern | Package | Used for |
|---|---|---|
| Builder | `com.freshmart.builder` | Building delivery orders step by step and checking every order rule first |
| Observer | `com.freshmart.observer` | Notifying customers (in-app and e-mail) whenever an order's status changes |
| Strategy | `com.freshmart.strategy` | Category delivery fee, minimum order, discount and tax rules (Table 1) |
| State | `com.freshmart.state` | Order lifecycle: Placed, Packed, Out for Delivery, Delivered, Cancelled |
| Decorator | `com.freshmart.decorator` | Building the bill in layers: product total, discount, delivery fee, tax |

## Technology

Java 21, JavaFX 21.0.5, SQLite (sqlite-jdbc 3.46.1.3), JUnit 5.11.3, Maven.

## How to run

- IntelliJ IDEA: File > Open > `pom.xml`, then run `com.freshmart.ui.K2703093_Launcher`.
- Terminal: `mvn javafx:run` starts the program, `mvn test` runs the 70 JUnit tests.

Demo accounts (created on first run): administrator `admin` / `admin123`, customer NIC `200012345678` / `customer123`.

## Folders

- `src/main/java` – application source (83 classes)
- `src/test/java` – JUnit tests and the screenshot helper used for the report
- `docs/diagrams` – PlantUML class diagram sources and images
- `docs/flowchart` – flow chart of the main algorithm and the script that draws it
