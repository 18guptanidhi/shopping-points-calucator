package com.shopping.points.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopping.points.entity.Customer;
import com.shopping.points.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetCustomers() throws Exception {

        Customer customer = new Customer();
        customer.setCustomerId(1L);
        customer.setCustomerName("John");

        List<Customer> customerList = List.of(customer);

        when(customerService.getCustomers())
                .thenReturn(customerList);

        mockMvc.perform(get("/customers")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].customerId").value(1))
                .andExpect(jsonPath("$[0].customerName").value("John"));
    }

    @Test
    void testCreateCustomer() throws Exception {

        Customer customer = new Customer();
        customer.setCustomerId(1L);
        customer.setCustomerName("John");

        when(customerService.addCustomer(anyString()))
                .thenReturn(customer);

        mockMvc.perform(post("/customers")
                        .content("John")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("John"));
    }

    @Test
    void testGetCustomer() throws Exception {

        Customer customer = new Customer();
        customer.setCustomerId(1L);
        customer.setCustomerName("John");

        when(customerService.getCustomer(1L))
                .thenReturn(customer);

        mockMvc.perform(get("/customers/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("John"));
    }
}