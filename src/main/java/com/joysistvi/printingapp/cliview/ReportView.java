package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.service.*;
import java.util.Scanner;

public class ReportView extends ConsoleView {
    private final ReportService report;

    public ReportView(ReportService report, Scanner scanner) {
        super(scanner);
        this.report = report;
    }

    public void handleMenu(User currentUser) {
        if (!isAdmin(currentUser)) return;
        while (true) {
            title("Reports");
            System.out.println("1. Sales and estimated profit");
            System.out.println("0. Back");
            int choice = promptForInt("Choose");
            switch (choice) {
                case 0 -> { return; }
                case 1 -> show();
                default -> System.out.println("Choose a listed number.");
            }
            pressEnterToContinue();
        }
    }

    private void show() {
        SalesReport data = report.generateReport();
        System.out.println("Total orders: " + data.getTotalOrders());
        System.out.println("Total sales: " + php(data.getTotalSales()));
        System.out.println("Payments collected: " + php(data.getPaymentsCollected()));
        System.out.println("Unpaid balance: " + php(data.getUnpaidBalance()));
        System.out.println("Estimated cost: " + php(data.getEstimatedCost()));
        System.out.println("Estimated profit: " + php(data.getEstimatedProfit()));
    }
}
