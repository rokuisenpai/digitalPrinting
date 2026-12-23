package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.*;
import com.joysistvi.printingapp.service.*;
import java.util.Scanner;

public class ServiceView extends ConsoleView {
    private final CatalogService catalog;

    public ServiceView(CatalogService catalog, Scanner scanner) {
        super(scanner);
        this.catalog = catalog;
    }

    public void handleMenu(User currentUser) {
        if (!isAdmin(currentUser)) return;
        while (true) {
            title("Services and prices");
            System.out.println("1. View catalog");
            System.out.println("2. Add service");
            System.out.println("3. Update service");
            System.out.println("4. Add option");
            System.out.println("5. Update option");
            System.out.println("6. Archive service");
            System.out.println("7. Restore service");
            System.out.println("8. Archive option");
            System.out.println("9. Restore option");
            System.out.println("0. Back");
            int choice = promptForInt("Choose");
            switch (choice) {
                case 0 -> { return; }
                case 1 -> showCatalog();
                case 2 -> result(catalog.addService(ask("Name"), amount("Price"), amount("Cost")));
                case 3 -> result(catalog.updateService(promptForInt("Service ID"), ask("Name"), amount("Price"), amount("Cost")));
                case 4 -> result(catalog.addOption(promptForInt("Service ID"), ask("SIZE, MATERIAL or PRINT_TYPE").toUpperCase(java.util.Locale.ROOT), ask("Name"), amount("Extra price"), amount("Extra cost")));
                case 5 -> result(catalog.updateOption(promptForInt("Option ID"), ask("Name"), amount("Extra price"), amount("Extra cost")));
                case 6 -> result(catalog.archiveService(promptForInt("Service ID")));
                case 7 -> result(catalog.restoreService(promptForInt("Service ID")));
                case 8 -> result(catalog.archiveOption(promptForInt("Option ID")));
                case 9 -> result(catalog.restoreOption(promptForInt("Option ID")));
                default -> System.out.println("Choose a listed number.");
            }
            pressEnterToContinue();
        }
    }

    private void showCatalog() {
        var items = catalog.listServices();
        if (items.isEmpty()) System.out.println("No active services.");
        for (Service item : items) {
            System.out.printf("#%d %s  Price %s  Cost %s%n", item.getId(), item.getName(),
                    php(item.getBasePrice()), php(item.getBaseCost()));
            for (String type : new String[]{"SIZE", "MATERIAL", "PRINT_TYPE"}) {
                for (ServiceOption o : catalog.listOptions(item.getId(), type)) {
                    System.out.printf("  %s #%d %s  +%s  Cost +%s%n", type, o.getId(),
                            o.getName(), php(o.getAddPrice()), php(o.getAddCost()));
                }
            }
        }
    }
}
