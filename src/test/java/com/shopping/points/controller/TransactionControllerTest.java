package com.shopping.points.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopping.points.entity.Transaction;
import com.shopping.points.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testAddTransaction() throws Exception {

        Transaction transaction = new Transaction();
        transaction.setTransactionId(1L);
        transaction.setCustomerId(101L);
        transaction.setTransactionAmount(250.0);

        Mockito.when(transactionService.addTransaction(Mockito.any(Transaction.class)))
                .thenReturn(transaction);

        mockMvc.perform(post("/customers/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transaction)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").value(1))
                .andExpect(jsonPath("$.customerId").value(101))
                .andExpect(jsonPath("$.transactionAmount").value(250.0));
    }

    @Test
    void testGetAllTransactions() throws Exception {

        Transaction transaction1 = new Transaction();
        transaction1.setTransactionId(1L);
        transaction1.setCustomerId(101L);
        transaction1.setTransactionAmount(100.0);

        Transaction transaction2 = new Transaction();
        transaction2.setTransactionId(2L);
        transaction2.setCustomerId(101L);
        transaction2.setTransactionAmount(200.0);

        List<Transaction> transactions = Arrays.asList(transaction1, transaction2);

        Mockito.when(transactionService.retrieveTransactions(101L))
                .thenReturn(transactions);

        mockMvc.perform(get("/customers/101/transactions")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].transactionId").value(1))
                .andExpect(jsonPath("$[0].transactionAmount").value(100.0))
                .andExpect(jsonPath("$[1].transactionId").value(2))
                .andExpect(jsonPath("$[1].transactionAmount").value(200.0));
    }
}