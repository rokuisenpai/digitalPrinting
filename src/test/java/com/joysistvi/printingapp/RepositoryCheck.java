package com.joysistvi.printingapp;

import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.repository.*;

// Run manually on your local XAMPP database. This check only reads data.
public class RepositoryCheck {
    public static void main(String[] args) {
        DbConnection db = new DbConnection();
        UserRepository users = new UserRepositoryImpl(db);
        CustomerRepository customers = new CustomerRepositoryImpl(db);
        ServiceRepository catalog = new ServiceRepositoryImpl(db);
        OrderRepository orders = new OrderRepositoryImpl(db);
        PaymentRepository payments = new PaymentRepositoryImpl(db);
        ReportRepository reports = new ReportRepositoryImpl(db);

        System.out.println("Active admin exists: " + users.adminExists());
        System.out.println("Active customers: " + customers.findAllActive().size());
        System.out.println("Active services: " + catalog.findAllActive().size());
        System.out.println("Shirt print options: " + catalog.findOptionsByServiceAndType(1, "PRINT_TYPE").size());
        System.out.println("Active orders: " + orders.findAllActive().size());
        System.out.println("Payments for order 1: " + payments.findByOrderId(1).size());
        System.out.println("Report order count: " + reports.countOrders());
    }
}
