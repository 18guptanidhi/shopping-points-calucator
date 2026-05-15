package com.shopping.points.service;

import com.shopping.points.entity.Customer;
import com.shopping.points.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setCustomerId(1L);
        customer.setCustomerName("John");
    }

    @Test
    void testGetCustomers() {
        List<Customer> customerList = Arrays.asList(customer);

        when(customerRepository.findAll()).thenReturn(customerList);

        List<Customer> result = customerService.getCustomers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John", result.get(0).getCustomerName());

        verify(customerRepository, times(1)).findAll();
    }

    @Test
    void testGetCustomer_Success() {
        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        Customer result = customerService.getCustomer(1L);

        assertNotNull(result);
        assertEquals(1L, result.getCustomerId());
        assertEquals("John", result.getCustomerName());

        verify(customerRepository, times(1)).findById(1L);
    }

    @Test
    void testGetCustomer_NotFound() {
        when(customerRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> customerService.getCustomer(1L)
        );

        assertEquals("Customer not found with id: 1", exception.getMessage());

        verify(customerRepository, times(1)).findById(1L);
    }

    @Test
    void testAddCustomer() {
        when(customerRepository.save(any(Customer.class)))
                .thenReturn(customer);

        Customer result = customerService.addCustomer("John");

        assertNotNull(result);
        assertEquals("John", result.getCustomerName());

        verify(customerRepository, times(1)).save(any(Customer.class));
    }
}