# Inventory Management System
Java 21 • Swing • JDBC • MySQL

## Windows setup
1. Extract the entire ZIP into a new writable folder. Keep the earlier practice files separate. No Maven or extra driver download is needed.
2. Start MySQL on localhost port 3306. If the inventory database already exists, skip setup.sql. Otherwise run setup.sql in MySQL Workbench once.
3. Double-click Run.bat and enter the same username and password as in Workbench. No password is stored in source. The account needs table creation and read/write permissions. The app creates missing products and movements tables using schema.sql. It does not reset existing rows or change existing column definitions.
4. Existing products in the same database appear automatically. Sales and purchases recorded here change that database. Previous sales from other tables are not imported.
5. For independent practice, double-click Demo.bat. It stores data locally in demo.mv.db. Nothing syncs to MySQL.

## Quick practice
In demo, add Monitor, Electronics, 12000, 5. Select Monitor, purchase 3, then select it again and sell 3. Stock returns to 5. Sales report shows INR 36,000.00. Selling 6 fails. Change the selling price and verify that the historical sale stays unchanged. Search by ID, name or category. Show all clears filters.

Update edits name, category and price. Change stock via Purchase or Sell. Products with history cannot be deleted. To test Delete, create a separate temporary product with zero opening stock. The low-stock threshold is 5 or fewer. Totals cover all items, even when filtered. Stock value uses selling prices. Purchases track units, not expense or profit.

## VS Code terminal (Windows)
Open the folder containing Main.java. Run these commands in order.

    javac -encoding UTF-8 -d out Main.java DBConnection.java Product.java InventoryManager.java InventoryGUI.java
    java -cp "out;lib/*" Main

For the offline demo, append demo after Main. If javac is missing, reopen VS Code and check javac -version. If login fails, confirm credentials, port and database in Workbench.

## Interview guide
- Main starts Swing, asks for credentials and opens the window. DBConnection connects via JDBC and creates missing tables.
- Product encapsulates product details, validates input and uses BigDecimal for money. MySQL generates IDs.
- InventoryGUI handles events. InventoryManager runs parameterized SQL for search and changes.
- A sale runs a conditional stock update and inserts a history row in one transaction. When stock is insufficient, no row changes. If history insertion fails, rollback restores the original stock. Each sale saves its price and item name.
- This is a single-operator desktop project inspired by inventory workflows. It has no SAP integration.

## Test from Windows terminal
    javac -d out *.java tests/Smoke.java
    java -cp "out;lib/*" Smoke

Smoke uses a disposable in-memory H2 database. It never connects to MySQL.
Bundled drivers are MySQL Connector/J 9.2.0 (see lib/Connector-License.txt) and H2 2.3.232 (MPL 2.0 or EPL 1.0, https://github.com/h2database/h2database/tree/version-2.3.232).
