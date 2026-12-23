# Digital Printing Order and Costing System

Open [Panel-Guide.html](Panel-Guide.html) in a browser for the Phase 6 handoff, team demo and defense questions. The editable copy is [HANDOFF.md](HANDOFF.md).

## Phase 5 — JUnit testing

Goal: check how each service handles valid and invalid input. The six test classes use temporary records in memory. They do not open MySQL, create real accounts or need an admin password. The complete file paths are in the team map below.

### Run all 34 tests

1. Open printing-app in IntelliJ with JDK 21 and load the Maven changes.
2. Right-click src/test/java and choose Run All Tests. Alternatively, open the Maven window and run Lifecycle > test, or enter mvn test in the folder containing pom.xml.
3. To run only one member's tests, open their test class and click the green arrow beside the class name. For example, mvn -Dtest=OrderServiceTest test runs the eight order tests.

| Class | Tests | Focus |
| --- | ---: | --- |
| UserServiceTest | 6 | BCrypt login, archived accounts and admin protection |
| CustomerServiceTest | 5 | Names, optional phone, updates and search |
| CatalogServiceTest | 5 | Price precision, limits and option ownership |
| OrderServiceTest | 8 | Stored prices, quantity, options and status |
| PaymentServiceTest | 6 | Payment history, exact balances and overpayments |
| ReportServiceTest | 4 | Totals, profit, unpaid balances and losses |

Each @Test starts with fresh data. The repository substitutes override only the methods needed for that test. For example, preventsOneCentOverpayment records PHP 1,200 on a PHP 2,000 order. It checks that the service rejects PHP 800.01, leaves the balance at PHP 800 and keeps just one payment.

Expected Maven summary:

~~~
Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
~~~

Validation Error messages are expected for deliberate invalid inputs. Check the test summary. If IntelliJ cannot resolve org.junit.jupiter, reload Maven and check your internet connection. If no tests appear, use the src/test/java folder and confirm it is marked as Test Sources Root. If an assertion fails, compare expected and actual values at the highlighted line.

### Separate database and console checks

These are outside the 34 unit tests. Use a fresh practice database, since the console walkthrough saves records. Follow Phase 4 below. With one paid order, verify these results in the admin Reports menu after each change:

| Action | Orders | Sales (PHP) | Collected (PHP) | Estimated profit (PHP) |
| --- | ---: | ---: | ---: | ---: |
| Pay 1200 then 800 | 1 | 2000 | 2000 | 700 |
| Orders > 6, archive by ID | 0 | 0 | 0 | 0 |
| Orders > 7, restore by ID | 1 | 2000 | 2000 | 700 |

Archive a practice staff account under Staff accounts > 4. Log out and confirm that account cannot sign in. Log back in as admin, restore it with option 5 and verify staff login works. Confirm a staff member cannot open Reports by typing 6 at the main menu.

Verification: 34 tests passed under JUnit Jupiter 5.10.0 using the standalone runner. The console checks used temporary H2 tables in MySQL compatibility mode. No H2 dependency was added. Maven plugin resolution and the Windows XAMPP environment were not verified here. Live database locking under simultaneous payments remains untested.

## Phase 4 — Run the console application

1. Extract the folder. Open printing-app in IntelliJ, select JDK 21 and load the Maven project. The Java target is 17.
2. Start MySQL in XAMPP. For phpMyAdmin also start Apache. Import schema.sql only for a fresh setup. Skip this step if printing_db already has the six tables. Use the local settings in src/main/java/com/joysistvi/printingapp/config/DbConnection.java (localhost port 3306, root, empty password) only on a private development machine.
3. Open src/main/java/com/joysistvi/printingapp/App.java. Run main once to create the IntelliJ configuration. The program runs without an admin. Choose 2 on the login screen to register a staff account. Step 4 is only needed for the admin account.
4. In Run > Edit Configurations select App. If needed use Modify options > Environment variables. Add PRINTING_ADMIN_PASSWORD with your own private password of at least six characters. Apply and run again. Choose 1 and enter admin and that password. After successful setup remove the variable from the configuration. Existing accounts keep their passwords. IntelliJ may display typed passwords. Use a private console and avoid screen sharing during login.
5. Alternatively run mvn compile exec:java in the printing-app directory with the environment variable set on the first launch.

Expected startup:

~~~
=== Digital Printing Order and Costing System ===
1. Log in
2. Register staff
0. Exit
Choose:
~~~

### Menu walkthrough

App creates a shared Scanner and connects repositories to services and services to the six menus. The shared helpers are in src/main/java/com/joysistvi/printingapp/cliview/ConsoleView.java. The file map below gives each view's full path. Choose 0 to return, log out or exit as shown. Press Enter after an action.

- Admin menu 5 > 2 creates a staff account. Log out and sign in as staff. Only Customers, Orders and Payments should appear.
- Customers > 2 adds a customer. Orders > 2 creates an order. Use the IDs displayed for the customer, T-Shirt, Large, Cotton and DTF. Enter 10. Expected total PHP 2,000.00. Note the order ID.
- Orders > 5 advances the status. Enter PRINTING, then repeat for READY. Try CLAIMED before paying. It should be blocked.
- Payments > 2 records a payment. Enter 1200. The balance is 800. Try 801 and check rejection. Pay 800, then use Orders > 5 to enter CLAIMED.
- Log back in as admin. Reports > 1 shows PHP 700.00 estimated profit if this is the only active order. Services and prices > 1 lists the current catalog. Changes to prices do not recalculate previous orders.
- Archive and restore are admin actions. Keep the IDs before archiving customers, orders, services and options because those restore menus use IDs. Archived accounts are listed under Staff accounts > 3.

If login fails, check the username, password and archive status. Changing the setup variable does not reset an existing account. For a connection error check XAMPP and port 3306. If Maven cannot find the driver or BCrypt, reload the project dependencies. The console walkthrough was tested with temporary H2 tables in MySQL compatibility mode. Verify with local XAMPP before presenting. No H2 dependency is required in this project.

## Phase 3 — service layer

Goal: apply business rules before saving data. The file map below lists the full paths for all six service interfaces and their implementations. Open each interface first to read the available operations, then its Impl class to follow the decisions. All six pairs are included.

1. UserServiceImpl hashes passwords with BCrypt and refuses archived logins. First-run setup uses username admin and admin@printing.local. In IntelliJ go to Run > Edit Configurations > Environment variables and set PRINTING_ADMIN_PASSWORD to a private password (at least six characters and at most 72 UTF-8 bytes). Do not commit it. Remove the variable after the real admin is created. The check below only creates in-memory accounts.
2. CustomerServiceImpl trims names and accepts an optional contact number.
3. CatalogServiceImpl checks prices, costs and option types. Use new BigDecimal("150.00") for money. The service rejects fractions smaller than a cent.
4. OrderServiceImpl checks option ownership, saves prices and costs, and moves one step at a time from PENDING to PRINTING to READY to CLAIMED. Ten shirts at 150 + 50 sell for 2000. Each costs 100 + 30, so estimated profit is 700.
5. PaymentServiceImpl subtracts payments from the stored order total. The payment repository also locks the order during its final balance check. The order repository checks the previous status before writing. These JDBC changes require live MySQL verification.
6. ReportServiceImpl subtracts collected payments from sales for the unpaid balance, and estimated costs from sales for profit. The repository filters archived orders.

### Run the service check

Open printing-app in IntelliJ, select JDK 21 and reload Maven. Open src/test/java/com/joysistvi/printingapp/ServiceCheck.java. Run its main method with the green arrow. It substitutes in-memory data for MySQL. No XAMPP or schema import is needed for this check.

Validation Error lines are expected because the check deliberately tries invalid entries. The last lines without the optional admin variable are:

~~~
Sales: PHP 2000
Estimated profit: PHP 700
Final balance: PHP 0
Status: CLAIMED
Checks passed: 29
~~~

With the variable set, 30 checks pass. If BCrypt is missing, reload Maven and check org.mindrot:jbcrypt:0.4. For an AssertionError, read the rule named in the error. If the admin password fails validation, edit the ServiceCheck run configuration. The main App and role-based menus are included in Phase 4. The service signatures do not carry the caller role, so only expose restricted operations through the appropriate authorized menu.

## Phase 2 — database access

The project contains Phase 1, DbConnection, six repository interfaces, six implementations and a read-only check. The file map below also lists the Phase 5 tests. Paths start at printing-app/.

Start with UserRepository.java. An interface lists the operations Java can call. UserRepositoryImpl.java supplies the SQL. For example, findByUsername binds the username to a question mark, runs the query and maps a matching row to a User. A missing row returns null. The service will check the archived flag and BCrypt password before allowing login. Never save a plain password.

Each implementation receives a DbConnection through its constructor. Try-with-resources closes JDBC resources even when a query fails. Writes return false on SQL errors. Reads log the error and throw IllegalStateException so a database failure cannot look like a zero balance or missing admin. Handle this in the future console layer.

New records start active. MySQL sets timestamps. ID lookups can return archived records for restoration. Option updates keep the original service and option type. Reports total payments separately so two payments cannot double the sales amount. Phase 3 services validate status changes, payments and other business rules. Do not use these repositories directly as a working checkout system.

### Run the read-only check on Windows

1. Extract the ZIP and open printing-app in IntelliJ. Select JDK 21 and load Maven changes.
2. Start MySQL in XAMPP. Start Apache if using phpMyAdmin. Import schema.sql once into a fresh local environment. Skip import if you already set up this database.
3. Open src/test/java/com/joysistvi/printingapp/RepositoryCheck.java and click the green Run arrow beside main. This reads the database without inserting or changing data.

Expected output immediately after importing the supplied script:

~~~
Active admin exists: false
Active customers: 0
Active services: 3
Shirt print options: 1
Active orders: 0
Payments for order 1: 0
Report order count: 0
~~~

Existing data can change the counts. App creates the admin on first launch. For “Communications link failure”, check MySQL and port 3306. For “Access denied”, check local credentials in DbConnection.java. For “Unknown database”, check the import. For “No suitable driver”, reload Maven and check the MySQL connector dependency.

## Leader — project setup

pom.xml and schema.sql are included. Included here is src/main/java/com/joysistvi/printingapp/config/DbConnection.java for MySQL. Open src/main/java/com/joysistvi/printingapp/App.java for login, the shared Scanner and menu routing.

## Leader — Users and Login

Login, first admin and staff accounts. Store only BCrypt hashes in the password field.

~~~

src/main/java/com/joysistvi/printingapp/model/User.java
src/main/java/com/joysistvi/printingapp/repository/UserRepository.java
src/main/java/com/joysistvi/printingapp/repository/UserRepositoryImpl.java
src/main/java/com/joysistvi/printingapp/service/UserService.java
src/main/java/com/joysistvi/printingapp/service/UserServiceImpl.java
src/main/java/com/joysistvi/printingapp/cliview/UserView.java
src/test/java/com/joysistvi/printingapp/UserServiceTest.java

~~~

## Customers

Customer names, contact numbers, search and archive.

~~~

src/main/java/com/joysistvi/printingapp/model/Customer.java
src/main/java/com/joysistvi/printingapp/repository/CustomerRepository.java
src/main/java/com/joysistvi/printingapp/repository/CustomerRepositoryImpl.java
src/main/java/com/joysistvi/printingapp/service/CustomerService.java
src/main/java/com/joysistvi/printingapp/service/CustomerServiceImpl.java
src/main/java/com/joysistvi/printingapp/cliview/CustomerView.java
src/test/java/com/joysistvi/printingapp/CustomerServiceTest.java

~~~

## Services and Prices

Base prices and costs, sizes, materials and print types.

~~~

src/main/java/com/joysistvi/printingapp/model/Service.java
src/main/java/com/joysistvi/printingapp/model/ServiceOption.java
src/main/java/com/joysistvi/printingapp/repository/ServiceRepository.java
src/main/java/com/joysistvi/printingapp/repository/ServiceRepositoryImpl.java
src/main/java/com/joysistvi/printingapp/service/CatalogService.java
src/main/java/com/joysistvi/printingapp/service/CatalogServiceImpl.java
src/main/java/com/joysistvi/printingapp/cliview/ServiceView.java
src/test/java/com/joysistvi/printingapp/CatalogServiceTest.java

~~~

## Orders and Pricing

Keep the price and cost at purchase time. Validate options, quantity and status changes.

~~~

src/main/java/com/joysistvi/printingapp/model/Order.java
src/main/java/com/joysistvi/printingapp/repository/OrderRepository.java
src/main/java/com/joysistvi/printingapp/repository/OrderRepositoryImpl.java
src/main/java/com/joysistvi/printingapp/service/OrderService.java
src/main/java/com/joysistvi/printingapp/service/OrderServiceImpl.java
src/main/java/com/joysistvi/printingapp/cliview/OrderView.java
src/test/java/com/joysistvi/printingapp/OrderServiceTest.java

~~~

## Payments

Record payments and calculate balances.

~~~

src/main/java/com/joysistvi/printingapp/model/Payment.java
src/main/java/com/joysistvi/printingapp/repository/PaymentRepository.java
src/main/java/com/joysistvi/printingapp/repository/PaymentRepositoryImpl.java
src/main/java/com/joysistvi/printingapp/service/PaymentService.java
src/main/java/com/joysistvi/printingapp/service/PaymentServiceImpl.java
src/main/java/com/joysistvi/printingapp/cliview/PaymentView.java
src/test/java/com/joysistvi/printingapp/PaymentServiceTest.java

~~~

## Reports

Compute sales and estimated profit for active orders. SalesReport has no database table.

~~~

src/main/java/com/joysistvi/printingapp/model/SalesReport.java
src/main/java/com/joysistvi/printingapp/repository/ReportRepository.java
src/main/java/com/joysistvi/printingapp/repository/ReportRepositoryImpl.java
src/main/java/com/joysistvi/printingapp/service/ReportService.java
src/main/java/com/joysistvi/printingapp/service/ReportServiceImpl.java
src/main/java/com/joysistvi/printingapp/cliview/ReportView.java
src/test/java/com/joysistvi/printingapp/ReportServiceTest.java

~~~

## Try the models

Open printing-app in IntelliJ with JDK 21. Load Maven, then run mvn clean compile in the project folder or use Maven > Lifecycle > compile. The expected Maven message is BUILD SUCCESS. No database is needed.

In IntelliJ Tools > JShell Console, use the compiled module classpath and try:

~~~java

import com.joysistvi.printingapp.model.User;

var staff = new User();

staff.setUsername("shopstaff");

staff.setRole("STAFF");

System.out.println(staff.getUsername() + " | " + staff.getRole() + " | archived=" + staff.isArchived());

~~~

Expected output: shopstaff | STAFF | archived=false

If the package is missing, compile first and select the printing-app module. For an invalid target release, select JDK 21 for Maven. If Maven is missing from your terminal, use the IntelliJ Maven window.

The SQL script is for a fresh local printing_db only. It creates tables and sample records. Avoid importing twice. Run App.java after database setup.