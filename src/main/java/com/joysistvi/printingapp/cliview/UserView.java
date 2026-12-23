package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.service.*;
import java.util.Scanner;

public class UserView extends ConsoleView {
    private final UserService user;

    public UserView(UserService user, Scanner scanner) {
        super(scanner);
        this.user = user;
    }

    public void manageStaff(User currentUser) {
        if (!isAdmin(currentUser)) return;
        while (true) {
            title("Staff accounts");
            System.out.println("1. Active accounts");
            System.out.println("2. Create staff");
            System.out.println("3. Archived accounts");
            System.out.println("4. Archive staff");
            System.out.println("5. Restore account");
            System.out.println("0. Back");
            int choice = promptForInt("Choose");
            switch (choice) {
                case 0 -> { return; }
                case 1 -> show(user.listActive());
                case 2 -> result(user.createStaff(ask("Username"), password(), ask("Email")));
                case 3 -> show(user.listArchived());
                case 4 -> result(user.archive(promptForInt("Staff ID")));
                case 5 -> result(user.restore(promptForInt("Account ID")));
                default -> System.out.println("Choose a listed number.");
            }
            pressEnterToContinue();
        }
    }

    private void show(java.util.List<User> accounts) {
        if (accounts.isEmpty()) System.out.println("No accounts.");
        for (User account : accounts) {
            System.out.printf("#%d  %s  %s  %s%n", account.getId(), account.getUsername(),
                    account.getEmail(), account.getRole());
        }
    }

    private String password() {
        if (System.console() != null) {
            char[] input = System.console().readPassword("Password: ");
            if (input == null) throw new java.util.NoSuchElementException();
            try {
                return new String(input);
            } finally {
                java.util.Arrays.fill(input, ' ');

            }
        }
        System.out.print("Password (visible in IDE): ");
        return scanner.nextLine();
    }

    public User showLoginMenu() {
        while (true) {
            title("Digital Printing Order and Costing System");
            System.out.println("1. Log in");
            System.out.println("2. Register staff");
            System.out.println("0. Exit");
            int choice = promptForInt("Choose");
            if (choice == 0) return null;
            if (choice == 2) {
                register();
                continue;
            }
            if (choice != 1) continue;
            User account = user.login(ask("Username"), password());
            if (allowed(account)) return account;
            System.out.println("Login failed. Check your credentials or account status.");
        }
    }

    private void register() {
        title("Register staff");
        String username = ask("Username");
        String password = password();
        System.out.println("Type the password again to confirm.");
        if (!password.equals(password())) {
            System.out.println("Passwords do not match.");
        } else if (user.createStaff(username, password, ask("Email"))) {
            System.out.println("Account created. You can now log in.");
        } else {
            System.out.println("Registration failed.");
        }
        pressEnterToContinue();
    }
}
