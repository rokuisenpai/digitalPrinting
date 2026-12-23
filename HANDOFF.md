# Digital Printing Order and Costing System

**Phase 6 · Team handoff and panel defense**

One shared Java console project for six presenters. Open the project folder containing pom.xml in IntelliJ. Use this guide to rehearse, then use the file index to find the code behind each answer.

## Opening statement

> Our system helps a printing shop answer three questions for each order. How much should the customer pay? How much is still unpaid? How much do we expect to earn after the entered production costs? We will follow one order for ten shirts from pricing to pickup and show how the same records produce the owner’s report.

The shop sells shirts, mugs and stickers. Employees enter orders at the counter. Customers have no login. Artwork uploads, online checkout, design editing and hardware control are outside this project. Each order covers a single service and quantity.

## Installation and rehearsal checklist

- [ ] Extract the ZIP. Open printing-app as a Maven project. Select JDK 21 and reload dependencies. The compiler targets Java 17.
- [ ] Run the six test classes from src/test/java or use `mvn test` in printing-app. Expect 34 passing tests. Deliberately invalid inputs produce validation messages. A failing assertion or a nonzero error count needs attention.
- [ ] Use a separate practice database environment. Start MySQL in XAMPP and Apache for phpMyAdmin. Import schema.sql once on a fresh setup. If printing_db already has the tables, skip import. Never clear live records for this demo.
- [ ] Check DbConnection.java. The supplied local settings use localhost, port 3306, database printing_db, user root and an empty password. Keep this configuration on a private practice machine.
- [ ] Run RepositoryCheck from the test folder. A fresh import should show three services, one shirt print option and zero orders. This check only reads records.
- [ ] Run App.java once to create its IntelliJ configuration. The program runs without an admin. Choose 2 on the login screen to register staff. To also create the admin account: Under Run → Edit Configurations → App → Environment variables, set that variable to a private password of at least six characters and at most 72 UTF-8 bytes.
- [ ] Run App again. Select 1, enter admin and the chosen password. Remove the variable after account creation. It does not reset an existing password. Hide the projector during login because the IDE can echo passwords.
- [ ] Use a practice staff account. Write down its ID and the customer and order IDs. Use the IDs shown on screen. Press Enter after actions and choose 0 to go back, log out or exit.
- [ ] Check the report before rehearsing. The totals below assume no other active orders. On a populated practice database compare the change from the starting totals.

**Troubleshooting.** For a missing driver or BCrypt class, reload Maven dependencies and check network access. For a connection error check the server and port. For access denied at startup, verify database credentials. For failed app login check the account’s archive flag and password. If no options appear, confirm the service has an active SIZE, MATERIAL and PRINT_TYPE.

## Six-person demonstration

Each presenter can read the quoted line and then perform the action. Menu numbers below start from the main menu. Use 0 to leave a submenu.

### Leader · Open the shop

> I use an administrator account to set up staff. Staff can also register from the login screen.

Log in as admin. Choose **5 → 2** to create a practice staff account with a unique username and email. Record its ID using **5 → 1**. Stay signed in for the catalog demonstration.

### Services · Explain the price

> Each product has a base selling price and a separate cost. Each option can change both amounts.

Open **4 → 1**. Show T-Shirt, Large, Cotton and DTF. Point out the PHP 150 base price, PHP 100 base cost, PHP 50 DTF price and PHP 30 DTF cost. Log out and sign in as staff. Try main menu 6 to demonstrate denied access.

### Customers · Find the buyer

> The order uses the customer’s ID, so two buyers can share a name without sharing an order.

Select **1 → 2** and add Ana Cruz with an optional practice contact number. Use **1 → 3** and search for Cruz. Note the correct customer ID.

### Orders · Calculate and protect the order

> We save the quoted price and cost with the order. A later catalog change leaves those amounts intact.

Select **2 → 2**. Choose Ana’s ID, T-Shirt, Large, Cotton, DTF and quantity 10. Record the order ID. Use **2 → 4** to show the unit price and balance. Use **2 → 5** twice to advance to PRINTING and READY. Try CLAIMED while unpaid. The order must remain READY.

### Payments · Show the rejection

> We check each payment against the remaining balance. Watch what happens if the cashier enters one peso too much.

Use **3 → 2** for each payment. Enter 1200, then try 801. The second entry must fail. Enter 800. Select **3 → 3** to show only two accepted payments. Return to **2 → 5** and enter CLAIMED. Verify the saved status using **2 → 4**. Log out.

### Reports · Reconcile the totals

> The customer paid PHP 2,000. Our entered costs total PHP 1,300, so our estimated profit is PHP 700.

Log in as admin. Use **6 → 1**. Archive the practice order with **2 → 6** and rerun the report. Restore with **2 → 7** using the saved ID. Rerun the report before finishing.

| Stage | Orders | Sales | Collected | Unpaid | Cost | Profit |
|---|---:|---:|---:|---:|---:|---:|
| First payment | 1 | 2,000 | 1,200 | 800 | 1,300 | 700 |
| Paid | 1 | 2,000 | 2,000 | 0 | 1,300 | 700 |
| Archived | 0 | 0 | 0 | 0 | 0 | 0 |
| Restored | 1 | 2,000 | 2,000 | 0 | 1,300 | 700 |

All amounts are PHP. To show the first row live, switch to admin after the first payment. The report counts every active order regardless of status. It has no date filter.

## Architecture and leader handoff

**Presentation** — App routes the logged-in user. Views read input and display results. One Scanner prevents different menus from competing for keyboard input.

**Business logic** — Services validate requests and compute amounts. For example, OrderServiceImpl asks CatalogService for option records and PaymentService for the remaining balance before pickup.

**Data access** — Repositories bind values to SQL placeholders and read rows into Java objects. Try-with-resources closes JDBC resources. Models carry data between the layers.

**Trace one payment.** PaymentView reads an amount → PaymentServiceImpl checks the order and unpaid balance → PaymentRepositoryImpl locks the order, rechecks the balance and inserts the payment in a transaction → PaymentView displays the updated balance.

**App.java is already wired.** Keep one DbConnection provider. Create the user, customer, service, order, payment and report repositories first. Build the payment service before the order service because orders depend on it. Pass the services and shared Scanner into the views. Call createDefaultAdminIfNone before the login loop. Logout returns to showLoginMenu. Registration on the login screen reuses createStaff and always creates a STAFF account.

## Database relationships

A primary key identifies one row. A foreign key points to another table’s primary key. Each line below reads from one parent to many possible child records.

~~~text
users     ──< orders          orders.user_id
users     ──< payments        payments.user_id
customers ──< orders          orders.customer_id
services  ──< service_options service_options.service_id
services  ──< orders          orders.service_id
orders    ──< payments        payments.order_id

service_options ──< orders    orders.size_option_id
service_options ──< orders    orders.material_option_id
service_options ──< orders    orders.print_option_id
~~~

The three option keys point to the same table. A foreign key checks that an option exists. The order service also checks that it belongs to the correct product, has the correct type and is active. SalesReport is calculated in memory. There is no seventh database table.

## Calculation sheet

| Calculation | Rule | Ten-shirt example |
|---|---|---|
| Unit selling price | Base price + size + material + print price | 150 + 0 + 0 + 50 = 200 |
| Unit production cost | Base cost + size + material + print cost | 100 + 0 + 0 + 30 = 130 |
| Order total | Unit price × quantity | 200 × 10 = 2,000 |
| Balance | Order total − accepted payments | 2,000 − 1,200 − 800 = 0 |
| Estimated cost | Sum of unit cost × quantity for active orders | 130 × 10 = 1,300 |
| Estimated profit | Active sales − estimated cost | 2,000 − 1,300 = 700 |

Use BigDecimal for money. Compare numeric values with compareTo or signum so 0 and 0.00 are treated as equal. SQL DECIMAL(10,2) allows eight digits before the decimal point and two after it.

## Panel questions and suggested answers

### Leader · Accounts and integration

**Why use interfaces?** Each interface defines what callers can request. During testing we can supply temporary records without opening the real database.

**How are passwords checked?** We store a salted BCrypt hash. On login BCrypt checks the supplied password against the stored hash. Archived accounts cannot log in.

**Where are permissions enforced?** App and the views check the user role before opening restricted menus or actions. The service methods do not independently authenticate the caller. Another client would require additional authorization checks.

### Customers

**Why allow a missing phone number?** The database allows an optional contact number. A customer still needs a name.

**Why keep the phone as text?** Text retains leading zeroes. The service limits it to 20 characters but does not verify ownership or country format.

**Why archive a customer?** This removes the customer from active selection while keeping the link to previous orders. The owner can restore the record by ID.

### Services and prices

**Why separate Service and ServiceOption?** A shirt may have many sizes, materials and print types. Separate rows let us add choices without changing the product table.

**Why call the Java class CatalogService?** Service already names the product model. CatalogService describes the operations that manage those products.

**Can a mug size be used for a shirt?** No. The order service compares the selected product ID and option type before saving.

### Orders

**What happens if tomorrow’s prices increase?** The order keeps unit_price, unit_cost and total_amount. Displayed catalog names are still looked up from their current records.

**Can staff skip straight to READY?** The implemented rule advances one step at a time from PENDING to PRINTING to READY to CLAIMED. The last transition also requires zero balance.

**What if a customer wants shirts and mugs?** We enter two orders for the same customer. The current schema permits one product per order.

### Payments

**Why save each payment separately?** We can show the amount, receipt time and receiving user for each installment. Summing the entries gives the total paid.

**How do you prevent overpayment?** The service checks the balance. The repository locks the order and checks it again before saving. A simultaneous-payment test on XAMPP is still needed.

**What if the database read fails?** Repository reads signal an error. A missing result must not be treated as a zero balance because that could permit an unpaid pickup.

### Reports

**Why is profit already PHP 700 after a partial payment?** Estimated profit uses the order value and entered cost. Cash collected is shown separately. The remaining PHP 800 is unpaid.

**Why calculate sales separately from payments?** Joining one order to two payments can repeat the order amount twice. Separate totals count the sale once while including both payments.

**Is PHP 700 the shop’s final net income?** No. The estimate depends on the entered costs. Expenses such as rent, waste or electricity are excluded unless included in those costs.

## Evidence and remaining checks

The standalone JUnit runner passed 34 service tests. Separate console checks used temporary H2 tables in MySQL compatibility mode. They included staff restrictions, payment rejection, pickup, order archive and restoration. The H2 test harness is separate from the project. The supplied application uses MySQL Connector/J.

Before presenting, run Maven and the walkthrough on the actual Windows/XAMPP computer. Maven could not resolve its plugin host in the build environment. No live XAMPP or concurrent payment result is claimed. To check concurrency in a practice database, use two sessions to attempt payments of 60 on the same order with a balance of 100. Expect one accepted payment and a final balance of 40. Verify the history after both attempts.

## Complete project file index

All paths start inside printing-app. Each feature owner maintains their own model, repository, service, view and test.

### Leader and shared files

| Project path | Responsibility |
|---|---|
| `pom.xml` | Java target, dependencies and Maven plugins. |
| `schema.sql` | Six tables, keys, sample products and options. |
| `README.md` | Setup instructions and earlier phase notes. |
| `HANDOFF.md` | Editable defense guide. |
| `Panel-Guide.html` | Offline, printable copy of this guide. |
| `src/main/java/com/joysistvi/printingapp/App.java` | Connects dependencies, runs login and routes the main menu. |
| `src/main/java/com/joysistvi/printingapp/config/DbConnection.java` | Opens a JDBC connection for each request. |
| `src/main/java/com/joysistvi/printingapp/cliview/ConsoleView.java` | Shared input, currency formatting, role checks and navigation. |
| `src/test/java/com/joysistvi/printingapp/RepositoryCheck.java` | Reads counts from the configured database. |
| `src/test/java/com/joysistvi/printingapp/ServiceCheck.java` | Runs sample service operations in memory. |

### Leader and accounts

| Project path | Responsibility |
|---|---|
| `src/main/java/com/joysistvi/printingapp/model/User.java` | Account credentials, role and archive state. |
| `src/main/java/com/joysistvi/printingapp/repository/UserRepository.java` | Defines methods for account lookup, creation and archive operations. |
| `src/main/java/com/joysistvi/printingapp/repository/UserRepositoryImpl.java` | Runs SQL for account lookup, creation and archive operations. |
| `src/main/java/com/joysistvi/printingapp/service/UserService.java` | Defines calls for BCrypt login, staff validation and first admin setup. |
| `src/main/java/com/joysistvi/printingapp/service/UserServiceImpl.java` | Implements BCrypt login, staff validation and first admin setup. |
| `src/main/java/com/joysistvi/printingapp/cliview/UserView.java` | Handles login and staff management. |
| `src/test/java/com/joysistvi/printingapp/UserServiceTest.java` | 6 isolated JUnit tests. |

### Customers

| Project path | Responsibility |
|---|---|
| `src/main/java/com/joysistvi/printingapp/model/Customer.java` | Buyer name, contact and archive state. |
| `src/main/java/com/joysistvi/printingapp/repository/CustomerRepository.java` | Defines methods for customer lookup, search and updates. |
| `src/main/java/com/joysistvi/printingapp/repository/CustomerRepositoryImpl.java` | Runs SQL for customer lookup, search and updates. |
| `src/main/java/com/joysistvi/printingapp/service/CustomerService.java` | Defines calls for name and contact validation. |
| `src/main/java/com/joysistvi/printingapp/service/CustomerServiceImpl.java` | Implements name and contact validation. |
| `src/main/java/com/joysistvi/printingapp/cliview/CustomerView.java` | Handles customers menu input and output. |
| `src/test/java/com/joysistvi/printingapp/CustomerServiceTest.java` | 5 isolated JUnit tests. |

### Services and prices

| Project path | Responsibility |
|---|---|
| `src/main/java/com/joysistvi/printingapp/model/Service.java` | Product with base price and cost. |
| `src/main/java/com/joysistvi/printingapp/model/ServiceOption.java` | One size, material or print choice and its price and cost additions. |
| `src/main/java/com/joysistvi/printingapp/repository/ServiceRepository.java` | Defines methods for product and option maintenance. |
| `src/main/java/com/joysistvi/printingapp/repository/ServiceRepositoryImpl.java` | Runs SQL for product and option maintenance. |
| `src/main/java/com/joysistvi/printingapp/service/CatalogService.java` | Defines calls for price limits and option types. |
| `src/main/java/com/joysistvi/printingapp/service/CatalogServiceImpl.java` | Implements price limits and option types. |
| `src/main/java/com/joysistvi/printingapp/cliview/ServiceView.java` | Handles services and prices menu input and output. |
| `src/test/java/com/joysistvi/printingapp/CatalogServiceTest.java` | 5 isolated JUnit tests. |

### Orders

| Project path | Responsibility |
|---|---|
| `src/main/java/com/joysistvi/printingapp/model/Order.java` | Selected IDs, quantity, stored prices and status. |
| `src/main/java/com/joysistvi/printingapp/repository/OrderRepository.java` | Defines methods for order storage, search and status changes. |
| `src/main/java/com/joysistvi/printingapp/repository/OrderRepositoryImpl.java` | Runs SQL for order storage, search and status changes. |
| `src/main/java/com/joysistvi/printingapp/service/OrderService.java` | Defines calls for pricing, option checks and pickup rules. |
| `src/main/java/com/joysistvi/printingapp/service/OrderServiceImpl.java` | Implements pricing, option checks and pickup rules. |
| `src/main/java/com/joysistvi/printingapp/cliview/OrderView.java` | Handles orders menu input and output. |
| `src/test/java/com/joysistvi/printingapp/OrderServiceTest.java` | 8 isolated JUnit tests. |

### Payments

| Project path | Responsibility |
|---|---|
| `src/main/java/com/joysistvi/printingapp/model/Payment.java` | Amount, order, receiver and payment time. |
| `src/main/java/com/joysistvi/printingapp/repository/PaymentRepository.java` | Defines methods for payment history, totals and transactional writes. |
| `src/main/java/com/joysistvi/printingapp/repository/PaymentRepositoryImpl.java` | Runs SQL for payment history, totals and transactional writes. |
| `src/main/java/com/joysistvi/printingapp/service/PaymentService.java` | Defines calls for payment limits and remaining balance. |
| `src/main/java/com/joysistvi/printingapp/service/PaymentServiceImpl.java` | Implements payment limits and remaining balance. |
| `src/main/java/com/joysistvi/printingapp/cliview/PaymentView.java` | Handles payments menu input and output. |
| `src/test/java/com/joysistvi/printingapp/PaymentServiceTest.java` | 6 isolated JUnit tests. |

### Reports

| Project path | Responsibility |
|---|---|
| `src/main/java/com/joysistvi/printingapp/model/SalesReport.java` | Computed sales, payments, costs and profit. |
| `src/main/java/com/joysistvi/printingapp/repository/ReportRepository.java` | Defines methods for totals for active orders. |
| `src/main/java/com/joysistvi/printingapp/repository/ReportRepositoryImpl.java` | Runs SQL for totals for active orders. |
| `src/main/java/com/joysistvi/printingapp/service/ReportService.java` | Defines calls for unpaid balance and estimated profit. |
| `src/main/java/com/joysistvi/printingapp/service/ReportServiceImpl.java` | Implements unpaid balance and estimated profit. |
| `src/main/java/com/joysistvi/printingapp/cliview/ReportView.java` | Handles reports menu input and output. |
| `src/test/java/com/joysistvi/printingapp/ReportServiceTest.java` | 4 isolated JUnit tests. |
