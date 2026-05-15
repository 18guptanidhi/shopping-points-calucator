package com.shopping.points.service;

import com.shopping.points.entity.Customer;

import java.util.List;

public interface CustomerService {

    List<Customer> getCustomers();

    Customer getCustomer(Long customerId);

    Customer addCustomer(String customerName);

}
