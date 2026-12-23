package com.joysistvi.printingapp;

import com.joysistvi.printingapp.cliview.*;
import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.User;
import com.joysistvi.printingapp.repository.*;
import com.joysistvi.printingapp.service.*;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class App extends ConsoleView {
    private final UserView users;
    private final CustomerView customers;
    private final ServiceView services;
    private final OrderView orders;
    private final PaymentView payments;
    private final ReportView reports;

    public App(DbConnection db, Scanner scanner) {
        super(scanner);
        UserRepository userRepo = new UserRepositoryImpl(db);
        CustomerRepository customerRepo = new CustomerRepositoryImpl(db);
        ServiceRepository serviceRepo = new ServiceRepositoryImpl(db);
        OrderRepository orderRepo = new OrderRepositoryImpl(db);
        PaymentRepository paymentRepo = new PaymentRepositoryImpl(db);
        ReportRepository reportRepo = new ReportRepositoryImpl(db);

        UserService accounts = new UserServiceImpl(userRepo);
        CustomerService clients = new CustomerServiceImpl(customerRepo);
        CatalogService catalog = new CatalogServiceImpl(serviceRepo);
        PaymentService billing = new PaymentServiceImpl(paymentRepo, orderRepo);
        OrderService sales = new OrderServiceImpl(orderRepo, catalog, billing);
        ReportService reporting = new ReportServiceImpl(reportRepo);

        users = new UserView(accounts, scanner);
        customers = new CustomerView(clients, scanner);
        services = new ServiceView(catalog, scanner);
        orders = new OrderView(sales, clients, catalog, billing, scanner);
        payments = new PaymentView(billing, sales, scanner);
        reports = new ReportView(reporting, scanner);
        accounts.createDefaultAdminIfNone();
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new App(new DbConnection(), scanner).run();
        } catch (NoSuchElementException e) {
            System.out.println("Input closed.");
        } catch (IllegalStateException e) {
            System.out.println("Cannot continue. " + e.getMessage());
        }
    }

    public void run() {
        while (true) {
            User current = users.showLoginMenu();
            if (current == null) return;
            mainMenu(current);
        }
    }

    private void mainMenu(User current) {
        while (true) {
            title(current.getUsername() + " | " + current.getRole());
            System.out.println("1. Customers");
            System.out.println("2. Orders");
            System.out.println("3. Payments");
            if (isAdmin(current)) {
                System.out.println("4. Services and prices");
                System.out.println("5. Staff accounts");
                System.out.println("6. Reports");
            }
            System.out.println("0. Log out");
            int choice = promptForInt("Choose");
            if (!isAdmin(current) && choice > 3) {
                System.out.println("Access denied.");
                continue;
            }
            try {
                switch (choice) {
                    case 0 -> { return; }
                    case 1 -> customers.handleMenu(current);
                    case 2 -> orders.handleMenu(current);
                    case 3 -> payments.handleMenu(current);
                    case 4 -> services.handleMenu(current);
                    case 5 -> users.manageStaff(current);
                    case 6 -> reports.handleMenu(current);
                    default -> System.out.println("Choose a listed number.");
                }
            } catch (IllegalStateException e) {
                System.out.println("Check the database connection before retrying.");
                pressEnterToContinue();
            }
        }
    }
}
