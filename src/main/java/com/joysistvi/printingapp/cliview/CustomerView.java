package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.service.*;
import java.util.Scanner;

public class CustomerView extends ConsoleView {
    private final CustomerService customer;

    public CustomerView(CustomerService customer, Scanner scanner) {
        super(scanner);
        this.customer = customer;
    }

    public void handleMenu(User currentUser) {
        if (!allowed(currentUser)) return;
        while (true) {
            title("Customers");
            System.out.println("1. List customers");
            System.out.println("2. Add customer");
            System.out.println("3. Search by name");
            System.out.println("4. Update customer");
            if (isAdmin(currentUser)) System.out.println("5. Archive customer");
            if (isAdmin(currentUser)) System.out.println("6. Restore customer");
            System.out.println("0. Back");
            int choice = promptForInt("Choose");
            if (choice > 4 && !isAdmin(currentUser)) {
                System.out.println("Access denied.");
                continue;
            }
            switch (choice) {
                case 0 -> { return; }
                case 1 -> show(customer.listActive());
                case 2 -> result(customer.createCustomer(ask("Name"), ask("Contact number (optional)")));
                case 3 -> show(customer.search(ask("Name")));
                case 4 -> result(customer.updateCustomer(promptForInt("Customer ID"), ask("New name"), ask("New contact number")));
                case 5 -> result(customer.archive(promptForInt("Customer ID")));
                case 6 -> result(customer.restore(promptForInt("Archived customer ID")));
                default -> System.out.println("Choose a listed number.");
            }
            pressEnterToContinue();
        }
    }

    private void show(java.util.List<Customer> customers) {
        if (customers.isEmpty()) System.out.println("No customers found.");
        for (Customer c : customers) {
            System.out.printf("#%d  %s  %s%n", c.getId(), c.getName(),
                    c.getContactNumber() == null ? "" : c.getContactNumber());
        }
    }
}
