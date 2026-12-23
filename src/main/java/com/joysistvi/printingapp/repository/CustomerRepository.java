package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.model.Customer;
import java.util.List;

public interface CustomerRepository {
    boolean save(Customer customer);
    boolean update(Customer customer);
    Customer findById(int id);
    List<Customer> findAllActive();
    List<Customer> findAllArchived();
    List<Customer> searchByName(String name);
    boolean archiveById(int id);
    boolean restoreById(int id);
}
