package com.shopping.points.service;

import com.shopping.points.entity.Transaction;
import com.shopping.points.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    @Test
    void testAddTransaction() {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(1L);
        transaction.setTransactionAmount(120.0);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        Transaction result = transactionService.addTransaction(transaction);
        assertNotNull(result);
        assertEquals(1L, result.getTransactionId());
        assertEquals(120.0, result.getTransactionAmount());
        verify(transactionRepository, times(1)).save(transaction);
    }

    @Test
    void testRetrieveTransactions_Success() {
        Long customerId = 1L;
        Transaction transaction = new Transaction();
        transaction.setTransactionId(1L);
        transaction.setTransactionAmount(200.0);
        List<Transaction> transactionList = List.of(transaction);
        when(transactionRepository.findAllByCustomerId(customerId)).thenReturn(transactionList);
        List<Transaction> result = transactionService.retrieveTransactions(customerId);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(200.0, result.get(0).getTransactionAmount());
        verify(transactionRepository, times(1)).findAllByCustomerId(customerId);
    }

    @Test
    void testRetrieveTransactions_EmptyList() {
        Long customerId = 1L;
        when(transactionRepository.findAllByCustomerId(customerId)).thenReturn(Collections.emptyList());
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> transactionService.retrieveTransactions(customerId));
        assertEquals("Transaction not found with for customerId: 1", exception.getMessage());
        verify(transactionRepository, times(1)).findAllByCustomerId(customerId);
    }

    @Test
    void testRetrieveTransactions_NullList() {
        Long customerId = 1L;
        when(transactionRepository.findAllByCustomerId(customerId)).thenReturn(null);
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> transactionService.retrieveTransactions(customerId));
        assertEquals("Transaction not found with for customerId: 1", exception.getMessage());
        verify(transactionRepository, times(1)).findAllByCustomerId(customerId);
    }
}