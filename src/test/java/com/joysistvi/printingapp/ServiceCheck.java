package com.joysistvi.printingapp;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.repository.*;
import com.joysistvi.printingapp.service.*;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

// Small in-memory substitutes let you try the services without changing MySQL.
public class ServiceCheck {
    private static int checks;

    private static void check(boolean passed, String rule) {
        if (!passed) throw new AssertionError(rule);
        checks++;
    }

    private static BigDecimal money(int amount) {
        return BigDecimal.valueOf(amount);
    }

    public static void main(String[] args) {
        Map<String, User> accounts = new HashMap<>();
        UserService users = new UserServiceImpl(new UserRepositoryImpl(null) {
            public boolean adminExists() { return accounts.containsKey("admin"); }
            public boolean save(User user) { return accounts.putIfAbsent(user.getUsername(), user) == null; }
            public User findByUsername(String username) { return accounts.get(username); }
        });
        String secret = System.getenv("PRINTING_ADMIN_PASSWORD");
        if (secret != null) {
            users.createDefaultAdminIfNone();
            users.createDefaultAdminIfNone();
            check(accounts.size() == 1 && users.login("admin", secret) != null, "First admin");
        }
        check(!users.createStaff("staff", "123", "staff@example.com"), "Short password");
        check(users.createStaff("staff", "sample123", "staff@example.com"), "Staff creation");
        check(!accounts.get("staff").getPassword().equals("sample123"), "Password hash");
        check(users.login("staff", "sample123") != null, "Correct login");
        check(users.login("staff", "wrong123") == null, "Wrong password");
        accounts.get("staff").setArchived(true);
        check(users.login("staff", "sample123") == null, "Archived login");

        CustomerService customers = new CustomerServiceImpl(new CustomerRepositoryImpl(null) {
            public boolean save(Customer customer) { return "Ana".equals(customer.getName()); }
        });
        check(customers.createCustomer(" Ana ", null), "Trim customer name");
        check(!customers.createCustomer(" ", null), "Blank name");

        Service shirt = new Service(1, "T-Shirt", money(150), money(100), false);
        Map<Integer, ServiceOption> options = Map.of(
                1, new ServiceOption(1, 1, "SIZE", "Large", money(0), money(0), false),
                2, new ServiceOption(2, 1, "MATERIAL", "Cotton", money(0), money(0), false),
                3, new ServiceOption(3, 1, "PRINT_TYPE", "DTF", money(50), money(30), false),
                4, new ServiceOption(4, 2, "SIZE", "11oz", money(0), money(0), false));
        CatalogService catalog = new CatalogServiceImpl(new ServiceRepositoryImpl(null) {
            public Service findServiceById(int id) { return id == 1 ? shirt : null; }
            public ServiceOption findOptionById(int id) { return options.get(id); }
        });
        check(!catalog.addService("Cap", money(-1), money(0)), "Negative price");
        check(!catalog.addOption(1, "OTHER", "A", money(0), money(0)), "Invalid type");

        Map<Integer, Order> saved = new HashMap<>();
        OrderRepository orders = new OrderRepositoryImpl(null) {
            public boolean save(Order order) {
                order.setId(1);
                saved.put(1, order);
                return true;
            }
            public Order findById(int id) { return saved.get(id); }
            public boolean updateStatus(int id, String status) {
                saved.get(id).setStatus(status);
                return true;
            }
        };
        PaymentService payments = new PaymentServiceImpl(new PaymentRepositoryImpl(null) {
            private BigDecimal paid = BigDecimal.ZERO;
            public boolean save(Payment payment) {
                paid = paid.add(payment.getAmount());
                return true;
            }
            public BigDecimal getTotalPaid(int id) { return paid; }
        }, orders);
        OrderService sales = new OrderServiceImpl(orders, catalog, payments);
        check(!sales.createOrder(1, 1, 1, 1, 2, 3, 0), "Zero quantity");
        check(!sales.createOrder(1, 1, 1, 4, 2, 3, 10), "Wrong service");
        check(!sales.createOrder(1, 1, 1, 2, 1, 3, 10), "Swapped options");
        check(sales.createOrder(1, 1, 1, 1, 2, 3, 10), "Create order");
        Order order = sales.getById(1);
        shirt.setBasePrice(money(999));
        check(order.getUnitPrice().compareTo(money(200)) == 0, "Stored unit price");
        check(order.getUnitCost().compareTo(money(130)) == 0, "Stored unit cost");
        check(order.getTotalAmount().compareTo(money(2000)) == 0, "Total");
        check(!sales.updateStatus(1, "READY"), "Skipped status");
        check(sales.updateStatus(1, "PRINTING"), "Printing");
        check(!sales.updateStatus(1, "PENDING"), "Backward status");
        check(sales.updateStatus(1, "READY"), "Ready");
        check(!payments.recordPayment(1, 1, money(0)), "Zero payment");
        check(payments.recordPayment(1, 1, money(1200)), "Partial payment");
        check(!payments.recordPayment(1, 1, money(801)), "Overpayment");
        check(!sales.updateStatus(1, "CLAIMED"), "Unpaid claim");

        ReportService reports = new ReportServiceImpl(new ReportRepositoryImpl(null) {
            public int countOrders() { return saved.size(); }
            public BigDecimal sumSales() { return order.getTotalAmount(); }
            public BigDecimal sumPayments() { return payments.getTotalPaid(1); }
            public BigDecimal sumEstimatedCost() {
                return order.getUnitCost().multiply(money(order.getQuantity()));
            }
        });
        SalesReport report = reports.generateReport();
        check(report.getUnpaidBalance().compareTo(money(800)) == 0, "Unpaid balance");
        check(report.getEstimatedProfit().compareTo(money(700)) == 0, "Estimated profit");
        check(payments.recordPayment(1, 1, money(800)), "Final payment");
        check(sales.updateStatus(1, "CLAIMED"), "Paid claim");
        System.out.println("Sales: PHP " + report.getTotalSales());
        System.out.println("Estimated profit: PHP " + report.getEstimatedProfit());
        System.out.println("Final balance: PHP " + payments.getBalance(1));
        System.out.println("Status: " + order.getStatus());
        System.out.println("Checks passed: " + checks);
    }
}
