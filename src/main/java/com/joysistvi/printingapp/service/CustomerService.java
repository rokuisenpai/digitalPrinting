package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Customer;
import java.util.List;

public interface CustomerService {
    boolean createCustomer(String name, String contactNumber);

    boolean updateCustomer(int id, String name, String contactNumber);

    Customer getById(int id);

    List<Customer> listActive();

    List<Customer> search(String name);

    boolean archive(int id);

    boolean restore(int id);
}
