package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.Customer;
import com.joysistvi.printingapp.repository.CustomerRepository;
import java.util.List;

public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    private boolean valid(String name, String contactNumber) {
        if (name == null || name.isBlank() || name.trim().length() > 100) {
            return invalid("Enter a customer name of 1 to 100 characters.");
        }
        if (contactNumber != null && contactNumber.trim().length() > 20) {
            return invalid("Contact number exceeds 20 characters.");
        }
        return true;
    }

    @Override
    public boolean createCustomer(String name, String contactNumber) {
        if (!valid(name, contactNumber)) return false;
        String phone = contactNumber == null ? "" : contactNumber.trim();
        return customerRepository.save(new Customer(0, name.trim(), phone, false));
    }

    @Override
    public boolean updateCustomer(int id, String name, String contactNumber) {
        if (id <= 0) return invalid("Invalid customer ID.");
        if (!valid(name, contactNumber)) return false;
        String phone = contactNumber == null ? "" : contactNumber.trim();
        return customerRepository.update(new Customer(id, name.trim(), phone, false));
    }

    @Override
    public Customer getById(int id) {
        return customerRepository.findById(id);
    }

    @Override
    public List<Customer> listActive() {
        return customerRepository.findAllActive();
    }

    @Override
    public List<Customer> search(String name) {
        return customerRepository.searchByName(name == null ? "" : name.trim());
    }

    @Override
    public boolean archive(int id) {
        return id > 0 ? customerRepository.archiveById(id) : invalid("Invalid ID.");
    }

    @Override
    public boolean restore(int id) {
        return id > 0 ? customerRepository.restoreById(id) : invalid("Invalid ID.");
    }

    private boolean invalid(String message) {
        System.out.println("Validation Error: " + message);
        return false;
    }
}
