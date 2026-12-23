package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Order;
import com.joysistvi.printingapp.model.Service;
import com.joysistvi.printingapp.model.ServiceOption;
import com.joysistvi.printingapp.repository.OrderRepository;
import java.util.List;
import java.math.BigDecimal;

public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final CatalogService catalogService;
    private final PaymentService paymentService;

    public OrderServiceImpl(OrderRepository orderRepository, CatalogService catalogService, PaymentService paymentService) {
        this.orderRepository = orderRepository;
        this.catalogService = catalogService;
        this.paymentService = paymentService;
    }

    private boolean matches(ServiceOption option, int serviceId, String type) {
        return option != null && !option.isArchived() && option.getServiceId() == serviceId
                && type.equals(option.getOptionType());
    }

    @Override
    public boolean createOrder(int customerId, int userId, int serviceId, int sizeOptionId, int materialOptionId, int printOptionId, int quantity) {
        if (customerId <= 0 || userId <= 0 || serviceId <= 0) return invalid("Invalid customer, user or service ID.");
        if (quantity <= 0) return invalid("Quantity must be greater than zero.");
        Service item = catalogService.getService(serviceId);
        if (item == null || item.isArchived()) return invalid("Choose an active service.");
        ServiceOption size = catalogService.getOption(sizeOptionId);
        ServiceOption material = catalogService.getOption(materialOptionId);
        ServiceOption print = catalogService.getOption(printOptionId);
        if (!matches(size, serviceId, "SIZE") || !matches(material, serviceId, "MATERIAL")
                || !matches(print, serviceId, "PRINT_TYPE")) {
            return invalid("Choose active size, material and print options for this service.");
        }

        // Store today's values so later changes to the catalog do not change this order.
        BigDecimal price = item.getBasePrice().add(size.getAddPrice())
                .add(material.getAddPrice()).add(print.getAddPrice());
        BigDecimal cost = item.getBaseCost().add(size.getAddCost())
                .add(material.getAddCost()).add(print.getAddCost());
        BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));
        BigDecimal limit = new BigDecimal("99999999.99");
        if (total.compareTo(limit) > 0 || cost.compareTo(limit) > 0) {
            return invalid("This order exceeds the database money limit.");
        }
        Order order = new Order(0, customerId, userId, serviceId, sizeOptionId, materialOptionId,
                printOptionId, quantity, price, cost, total, "PENDING", null, false);
        return orderRepository.save(order);
    }

    @Override
    public boolean updateStatus(int orderId, String newStatus) {
        Order order = getById(orderId);
        if (order == null || order.isArchived()) return invalid("Choose an active order.");
        List<String> steps = List.of("PENDING", "PRINTING", "READY", "CLAIMED");
        int current = steps.indexOf(order.getStatus());
        if (current < 0 || current + 1 >= steps.size() || !steps.get(current + 1).equals(newStatus)) {
            return invalid("Move forward one status at a time.");
        }
        if ("CLAIMED".equals(newStatus) && paymentService.getBalance(orderId).signum() != 0) {
            return invalid("Pay the full balance before claiming.");
        }
        return orderRepository.updateStatus(orderId, newStatus);
    }

    @Override
    public Order getById(int id) {
        return orderRepository.findById(id);
    }

    @Override
    public List<Order> listActive() {
        return orderRepository.findAllActive();
    }

    @Override
    public List<Order> search(String name) {
        return orderRepository.searchByCustomerName(name == null ? "" : name.trim());
    }

    @Override
    public boolean archive(int id) {
        return id > 0 ? orderRepository.archiveById(id) : invalid("Invalid ID.");
    }

    @Override
    public boolean restore(int id) {
        return id > 0 ? orderRepository.restoreById(id) : invalid("Invalid ID.");
    }

    private boolean invalid(String message) {
        System.out.println("Validation Error: " + message);
        return false;
    }
}
