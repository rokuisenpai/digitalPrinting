package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.model.Order;
import java.util.List;

public interface OrderRepository {
    boolean save(Order order);
    Order findById(int id);
    List<Order> findAllActive();
    List<Order> searchByCustomerName(String name);
    boolean updateStatus(int id, String status);
    boolean archiveById(int id);
    boolean restoreById(int id);
}
