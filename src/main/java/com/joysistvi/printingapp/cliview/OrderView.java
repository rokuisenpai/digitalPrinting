package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.service.*;
import java.util.Scanner;

public class OrderView extends ConsoleView {
    private final OrderService order;
    private final CustomerService customer;
    private final CatalogService catalog;
    private final PaymentService payment;

    public OrderView(OrderService order, CustomerService customer, CatalogService catalog, PaymentService payment, Scanner scanner) {
        super(scanner);
        this.order = order;
        this.customer = customer;
        this.catalog = catalog;
        this.payment = payment;
    }

    public void handleMenu(User currentUser) {
        if (!allowed(currentUser)) return;
        while (true) {
            title("Orders");
            System.out.println("1. List orders");
            System.out.println("2. Create order");
            System.out.println("3. Search by customer");
            System.out.println("4. View details");
            System.out.println("5. Update status");
            if (isAdmin(currentUser)) System.out.println("6. Archive order");
            if (isAdmin(currentUser)) System.out.println("7. Restore order");
            System.out.println("0. Back");
            int choice = promptForInt("Choose");
            if (choice > 5 && !isAdmin(currentUser)) {
                System.out.println("Access denied.");
                continue;
            }
            switch (choice) {
                case 0 -> { return; }
                case 1 -> show(order.listActive());
                case 2 -> create(currentUser);
                case 3 -> show(order.search(ask("Customer name")));
                case 4 -> details();
                case 5 -> advance();
                case 6 -> result(order.archive(promptForInt("Order ID")));
                case 7 -> result(order.restore(promptForInt("Archived order ID")));
                default -> System.out.println("Choose a listed number.");
            }
            pressEnterToContinue();
        }
    }

    private void show(java.util.List<Order> orders) {
        if (orders.isEmpty()) System.out.println("No orders found.");
        for (Order o : orders) {
            System.out.printf("#%d  %s  %d x %s  %s  %s%n", o.getId(),
                    customer.getById(o.getCustomerId()).getName(), o.getQuantity(),
                    catalog.getService(o.getServiceId()).getName(), php(o.getTotalAmount()), o.getStatus());
        }
    }

    private void details() {
        Order o = order.getById(promptForInt("Order ID"));
        if (o == null || o.isArchived()) {
            System.out.println("Active order not found.");
            return;
        }
        show(java.util.List.of(o));
        System.out.printf("%s / %s / %s%n", catalog.getOption(o.getSizeOptionId()).getName(),
                catalog.getOption(o.getMaterialOptionId()).getName(),
                catalog.getOption(o.getPrintOptionId()).getName());
        System.out.println("Unit price: " + php(o.getUnitPrice()));
        System.out.println("Balance: " + php(payment.getBalance(o.getId())));
        System.out.println("Created: " + o.getCreatedAt());
    }

    private int choose(int serviceId, String type) {
        var options = catalog.listOptions(serviceId, type);
        if (options.isEmpty()) {
            System.out.println("No active options for " + type + ". Ask the admin to add one.");
            return 0;
        }
        for (ServiceOption o : options) {
            System.out.printf("#%d  %s  +%s%n", o.getId(), o.getName(), php(o.getAddPrice()));
        }
        while (true) {
            int id = promptForInt(type + " ID (0 cancels)");
            if (id == 0) return 0;
            for (ServiceOption o : options) if (o.getId() == id) return id;
            System.out.println("Choose a listed option.");
        }
    }

    private void create(User currentUser) {
        var clients = customer.listActive();
        if (clients.isEmpty()) {
            System.out.println("Add a customer first.");
            return;
        }
        for (Customer c : clients) System.out.println("#" + c.getId() + "  " + c.getName());
        int clientId = promptForInt("Customer ID (0 cancels)");
        if (clientId == 0) return;
        Customer client = customer.getById(clientId);
        if (client == null || client.isArchived()) {
            System.out.println("Active customer not found.");
            return;
        }
        for (Service item : catalog.listServices()) {
            System.out.printf("#%d  %s  %s%n", item.getId(), item.getName(), php(item.getBasePrice()));
        }
        int id = promptForInt("Service ID (0 cancels)");
        if (id == 0) return;
        Service item = catalog.getService(id);
        if (item == null || item.isArchived()) {
            System.out.println("Active service not found.");
            return;
        }
        int size = choose(id, "SIZE");
        if (size == 0) return;
        int material = choose(id, "MATERIAL");
        if (material == 0) return;
        int print = choose(id, "PRINT_TYPE");
        if (print == 0) return;
        int quantity = promptForInt("Quantity");
        if (order.createOrder(clientId, currentUser.getId(), id, size, material, print, quantity)) {
            System.out.println("Order saved. Orders for " + client.getName());
            show(order.search(client.getName()));
        } else {
            System.out.println("Order not saved.");
        }
    }

    private void advance() {
        int id = promptForInt("Order ID");
        Order selected = order.getById(id);
        if (selected == null || selected.isArchived()) {
            System.out.println("Active order not found.");
            return;
        }
        System.out.println("Current status: " + selected.getStatus());
        String next = ask("New status (PRINTING, READY, CLAIMED)").toUpperCase(java.util.Locale.ROOT);
        result(order.updateStatus(id, next));
    }
}
