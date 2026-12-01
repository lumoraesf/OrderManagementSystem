# Order Management System

Desktop application for a small shop that sells laptops, keyboards, monitors and accessories.
A shop employee can record customer orders, see the products of each order, change an order
when the customer changes their mind, find orders by ID and delete orders entered by mistake.
Orders are saved to a local JSON file, so they are still there after the application is closed.

Course project for *Introduction to Software Engineering* by Omar Sharaf, Luiza Moraes and Ilyes Tallaa.

## Features

| Requirement | What the application does |
|---|---|
| FR1 | Create an order with a unique order ID and a customer name |
| FR2 | Add one or more products (name, unit price, quantity) to an order |
| FR3 | List all saved orders and the products of the selected order |
| FR4 | Search for an order by its ID |
| FR5 | Edit an order: customer name, quantities, add or remove products |
| FR6 | Delete an order after a confirmation dialog |
| FR7 | Calculate each line subtotal and the order total (exact euro amounts with `BigDecimal`) |
| FR8 | Save and load all orders from a local JSON file |
| FR9 | Clear messages for invalid data, missing orders and successful operations |

Input is validated (no empty fields, no negative prices, quantities must be whole numbers ≥ 1),
and file problems are reported without crashing. A damaged orders file is kept as `orders.json.bak`.

## Technologies

Java 17 · JavaFX 21 (FXML) · Maven · Gson (JSON) · JUnit 5

## Requirements

- **JDK 17 or newer** (`java -version` and `javac -version` should both work).
  JavaFX does **not** need to be installed: Maven downloads it.
- **Maven 3.8 or newer** (`mvn -v`), or an IDE with Maven support (IntelliJ IDEA, Eclipse, VS Code).
- Internet access the first time you build, so Maven can download the dependencies.

## Project structure

```
src/main/java/com/shop/oms/
├── OrderManagementApp.java     JavaFX entry point: creates the objects and opens the main window
├── Launcher.java               main class of the packaged .jar
├── model/                      Order, OrderLine (data + subtotal/total)
├── service/                    OrderService (business rules), OrderValidator, ValidationException
├── persistence/                OrderRepository (interface), JsonOrderRepository, StorageException
├── controller/                 MainController, OrderFormController (JavaFX controllers)
└── view/                       MessageHelper (dialogs)
src/main/resources/com/shop/oms/
├── view/MainView.fxml          main window layout
├── view/OrderFormView.fxml     order form layout
└── sample-orders.json          demonstration data
src/test/java/com/shop/oms/     JUnit 5 tests
```

The interface (view + controller), the business logic (service + model) and the data storage
(persistence) are kept in separate packages. Business classes contain no JavaFX code.

## Setup

```bash
git clone <repository-url>
cd order-management-system
```

## Run during development

```bash
mvn clean javafx:run
```

## Test

```bash
mvn test
```

This runs 36 unit tests (order totals, quantities, invalid prices and quantities,
missing orders, duplicate IDs, editing, deleting, and saving/loading the JSON file).
The results are in `target/surefire-reports/`.

## Build the .jar

```bash
mvn clean package
```

This runs the tests and creates **`target/order-management-system.jar`**, a single runnable jar
that already contains JavaFX and Gson.

Run it with:

```bash
java -jar target/order-management-system.jar
```

(On Windows you can also double-click the jar if `.jar` files are opened with Java.)

### JavaFX and the operating system

JavaFX contains native code, so by default the jar includes the JavaFX files for the
**operating system it was built on**. Build it on the same kind of computer that will run it
(for example, build it on the lab computer). To build one jar that runs on Windows, macOS
(Intel and Apple Silicon) and Linux, use:

```bash
mvn clean package -Pall-platforms
```

The main class of the jar is `com.shop.oms.Launcher` and not `OrderManagementApp`, because
JavaFX refuses to start from a single jar when the main class extends `Application`
("JavaFX runtime components are missing"). No extra launcher, `--module-path` or
separately installed JavaFX SDK is needed.

## Where the orders are saved

```
<your home folder>/OrderManagementSystem/orders.json
```

On the first start this file does not exist yet, so the application copies **four sample
orders** (1001–1004) into it for the demonstration. Delete the file to get the sample orders back.

To use another file (for example, a clean one for testing), start the jar with:

```bash
java -Doms.data=my-orders.json -jar target/order-management-system.jar
```

## How to use it

1. **New order**: type the order ID and customer name, then for each product type the name,
   unit price and quantity and click **Add product**. The subtotals and total update
   immediately. Click **Save**.
2. **Search**: type an order ID in the box at the top and press Enter or click **Search**.
3. **Edit**: select an order (or double-click it). To change a quantity, select the product,
   type the new quantity and click **Change quantity**. Click **Save**, or **Cancel** to keep
   the order unchanged. The order ID cannot be changed.
4. **Delete**: select an order, click **Delete** and confirm.

Prices can be typed as `19.99` or `19,99`.

## Troubleshooting

| Problem | Solution |
|---|---|
| `Error: JavaFX runtime components are missing` | Run the jar built by `mvn package` (`target/order-management-system.jar`), not the classes directly, or use `mvn javafx:run`. |
| `UnsupportedClassVersionError` | Your Java is older than 17. Install JDK 17 or newer. |
| Jar built on one OS does not start on another | Build on that OS, or build with `-Pall-platforms`. |
| "The orders file is damaged" at start-up | The file was kept as `orders.json.bak`; the app starts with an empty list. |
