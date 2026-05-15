package com.shopping.points.service;

import com.shopping.points.entity.Customer;
import com.shopping.points.exception.CustomerNotFoundException;
import com.shopping.points.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {
    @Autowired
    CustomerRepository customerRepository;

    @Override
    public List<Customer> getCustomers() {
        Iterator<Customer> iterator = customerRepository.findAll().iterator();
        List<Customer> customers = new ArrayList<>();
        iterator.forEachRemaining(customers::add);
        return customers;
    }

    @Override
    public Customer getCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }

    @Override
    public Customer addCustomer(String customerName) {
        Customer customer = new Customer();
        customer.setCustomerName(customerName);
        return customerRepository.save(customer);
    }
}
