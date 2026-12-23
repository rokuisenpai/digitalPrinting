package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.service.*;
import java.util.Scanner;

public class PaymentView extends ConsoleView {
    private final PaymentService payment;
    private final OrderService order;

    public PaymentView(PaymentService payment, OrderService order, Scanner scanner) {
        super(scanner);
        this.payment = payment;
        this.order = order;
    }

    public void handleMenu(User currentUser) {
        if (!allowed(currentUser)) return;
        while (true) {
            title("Payments");
            System.out.println("1. View balance");
            System.out.println("2. Record payment");
            System.out.println("3. Payment history");
            System.out.println("0. Back");
            int choice = promptForInt("Choose");
            switch (choice) {
                case 0 -> { return; }
                case 1 -> inspect(currentUser, 1);
                case 2 -> inspect(currentUser, 2);
                case 3 -> inspect(currentUser, 3);
                default -> System.out.println("Choose a listed number.");
            }
            pressEnterToContinue();
        }
    }

    private void inspect(User currentUser, int action) {
        int id = promptForInt("Order ID");
        Order selected = order.getById(id);
        if (selected == null || selected.isArchived()) {
            System.out.println("Active order not found.");
            return;
        }
        System.out.println("Order total: " + php(selected.getTotalAmount()));
        System.out.println("Paid: " + php(payment.getTotalPaid(id)));
        System.out.println("Balance: " + php(payment.getBalance(id)));
        if (action == 2) {
            if (payment.recordPayment(id, currentUser.getId(), amount("Payment"))) {
                System.out.println("Payment saved. Balance: " + php(payment.getBalance(id)));
            } else {
                System.out.println("Payment not recorded.");
            }
        } else if (action == 3) {
            var history = payment.getPayments(id);
            if (history.isEmpty()) System.out.println("No payments yet.");
            for (Payment p : history) {
                System.out.printf("#%d  %s  %s  Received by user #%d%n",
                        p.getId(), p.getPaidAt(), php(p.getAmount()), p.getUserId());
            }
        }
    }
}
