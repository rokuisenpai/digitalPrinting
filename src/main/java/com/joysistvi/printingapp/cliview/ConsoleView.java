package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.service.*;
import java.util.Scanner;
import java.math.BigDecimal;
import java.util.Locale;

public abstract class ConsoleView {
    protected final Scanner scanner;

    protected ConsoleView(Scanner scanner) {
        this.scanner = scanner;
    }

    protected String ask(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    protected int promptForInt(String label) {
        while (true) {
            try {
                return Integer.parseInt(ask(label));
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    protected BigDecimal amount(String label) {
        while (true) {
            String value = ask(label + " (PHP)");
            if (value.matches("[0-9]{1,8}([.][0-9]{1,2})?")) return new BigDecimal(value);
            System.out.println("Use a number like 150.00 without commas.");
        }
    }

    protected String php(BigDecimal value) {
        return String.format(Locale.US, "PHP %,.2f", value);
    }

    protected boolean isAdmin(User user) {
        return user != null && !user.isArchived() && "ADMIN".equals(user.getRole());
    }

    protected boolean allowed(User user) {
        return isAdmin(user) || (user != null && !user.isArchived() && "STAFF".equals(user.getRole()));
    }

    protected void result(boolean saved) {
        System.out.println(saved ? "Saved." : "No changes made.");
    }

    protected void clearScreen() {
        if (System.console() != null) System.out.print("\033[H\033[2J");
        else System.out.println();
    }

    protected void pressEnterToContinue() {
        ask("Press Enter to continue");
    }

    protected void title(String name) {
        clearScreen();
        System.out.println("=== " + name + " ===");
    }
}
