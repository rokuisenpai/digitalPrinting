package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Order;
import java.util.List;

public interface OrderService {
    boolean createOrder(int customerId, int userId, int serviceId, int sizeOptionId, int materialOptionId, int printOptionId, int quantity);

    boolean updateStatus(int orderId, String newStatus);

    Order getById(int id);

    List<Order> listActive();

    List<Order> search(String name);

    boolean archive(int id);

    boolean restore(int id);
}
