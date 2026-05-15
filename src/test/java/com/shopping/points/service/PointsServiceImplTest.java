package com.shopping.points.service;

import com.shopping.points.entity.Customer;
import com.shopping.points.entity.Transaction;
import com.shopping.points.exception.CustomerNotFoundException;
import com.shopping.points.exception.InvalidMonthException;
import com.shopping.points.exception.TransactionsNotFoundException;
import com.shopping.points.model.Points;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class PointsServiceImplTest {

    @Mock
    CustomerServiceImpl customerService;
    @Mock
    private TransactionServiceImpl transactionService;
    @Mock
    Clock clock;
    @InjectMocks
    private PointsServiceImpl pointsService;

    @Test
    void testGetPointsByCustomerIdForInvalidMonth() {
        Assertions.assertThrows(InvalidMonthException.class, () -> pointsService.getPointsByCustomerId(101L, 0));
        Assertions.assertThrows(InvalidMonthException.class, () -> pointsService.getPointsByCustomerId(101L, 13));
    }

    @Test
    void testGetPointsByCustomerIdForInvalidCustomer() {
        when(customerService.getCustomer(any())).thenThrow(new CustomerNotFoundException(101L));
        Assertions.assertThrows(CustomerNotFoundException.class, () -> pointsService.getPointsByCustomerId(101L, 3));
    }

    @Test
    void testGetPointsByCustomerIdNoTransactions() {
        when(customerService.getCustomer(any())).thenReturn(mock(Customer.class));
        when(transactionService.retrieveTransactions(any())).thenThrow(new TransactionsNotFoundException(101L));
        Assertions.assertThrows(TransactionsNotFoundException.class, () -> pointsService.getPointsByCustomerId(101L, 3));
    }

    @Test
    void testGetPointsByCustomerId() {
        setUpForValidTest();
        Long customerId = 101L;
        List<Transaction> transactions = createTransactions();
        List<Transaction> filteredTransactions1 = transactions.stream()
                .filter(t -> t.getCustomerId().equals(customerId))
                .filter(t -> !t.getTransactionDate().before(getDateBasedOnOffSetDays(30))
                        && !t.getTransactionDate().after(getDateBasedOnOffSetDays(0)))
                .toList();

        List<Transaction> filteredTransactions2 = transactions.stream()
                .filter(t -> t.getCustomerId().equals(customerId))
                .filter(t -> !t.getTransactionDate().before(getDateBasedOnOffSetDays(60))
                        && !t.getTransactionDate().after(getDateBasedOnOffSetDays(30)))
                .toList();

        List<Transaction> filteredTransactions3 = transactions.stream()
                .filter(t -> t.getCustomerId().equals(customerId))
                .filter(t -> !t.getTransactionDate().before(getDateBasedOnOffSetDays(90))
                        && !t.getTransactionDate().after(getDateBasedOnOffSetDays(60)))
                .toList();
        when(transactionService.retrieveTransactions(customerId,
                getDateBasedOnOffSetDays(30),
                getDateBasedOnOffSetDays(0)))
                .thenReturn(filteredTransactions1);

        when(transactionService.retrieveTransactions(customerId,
                getDateBasedOnOffSetDays(60),
                getDateBasedOnOffSetDays(30)))
                .thenReturn(filteredTransactions2);

        when(transactionService.retrieveTransactions(customerId,
                getDateBasedOnOffSetDays(90),
                getDateBasedOnOffSetDays(60)))
                .thenReturn(filteredTransactions3);

        Points result = pointsService.getPointsByCustomerId(customerId, 3);
        Map<String, Long> monthlyPoints = result.getLastMonthsPoints();
        assertEquals(3, monthlyPoints.size());
        assertEquals(0L, monthlyPoints.get("Last Month : 1"));
        assertEquals(125L, monthlyPoints.get("Last Month : 2"));
        assertEquals(210L, monthlyPoints.get("Last Month : 3"));
        assertEquals(335L, result.getTotalPoints());
    }

    @Test
    void testPointsCalculationForSameMonthTwoTransactionsAbove100() {
        setUpForValidTest();
        Long customerId = 2L;
        Transaction transaction1 = new Transaction();
        transaction1.setTransactionAmount(120.0);
        Transaction transaction2 = new Transaction();
        transaction2.setTransactionAmount(140.0);
        List<Transaction> transactions = List.of(transaction1, transaction2);
        when(transactionService.retrieveTransactions(eq(customerId),
                any(Timestamp.class),
                any(Timestamp.class)))
                .thenReturn(transactions);
        Points result = pointsService.getPointsByCustomerId(customerId, 1);
        Map<String, Long> monthlyPoints = result.getLastMonthsPoints();
        assertEquals(1, monthlyPoints.size());
        assertEquals(220L, monthlyPoints.get("Last Month : 1"));
        assertEquals(220L, result.getTotalPoints());
    }

    @Test
    void testPointsCalculationForDiffMonthTransactionsAbove100() {
        setUpForValidTest();
        Long customerId = 2L;
        Transaction transaction1 = new Transaction();
        transaction1.setTransactionAmount(120.0);
        Transaction transaction2 = new Transaction();
        transaction2.setTransactionAmount(140.0);
        List<Transaction> transactions1 = List.of(transaction1);
        List<Transaction> transactions2 = List.of(transaction2);
        when(transactionService.retrieveTransactions(eq(customerId), any(Timestamp.class),
                any(Timestamp.class)))
                .thenReturn(transactions2).thenReturn(transactions1);
        Points result = pointsService.getPointsByCustomerId(customerId, 2);
        Map<String, Long> monthlyPoints = result.getLastMonthsPoints();
        assertEquals(2, monthlyPoints.size());
        assertEquals(90L, monthlyPoints.get("Last Month : 1"));
        assertEquals(130L, monthlyPoints.get("Last Month : 2"));
        assertEquals(220L, result.getTotalPoints());
    }

    @Test
    void testPointsCalculationAbove100() {
        setUpForValidTest();
        Long customerId = 2L;
        Transaction transaction = new Transaction();
        transaction.setTransactionAmount(120.0);
        List<Transaction> transactions = List.of(transaction);
        when(transactionService.retrieveTransactions(eq(customerId),
                any(Timestamp.class),
                any(Timestamp.class)))
                .thenReturn(transactions);
        Points result = pointsService.getPointsByCustomerId(customerId, 1);
        assertEquals(90L, result.getTotalPoints());
    }

    @Test
    void testPointsCalculationBetween50And100() {
        setUpForValidTest();
        Long customerId = 3L;
        Transaction transaction = new Transaction();
        transaction.setTransactionAmount(80.0);
        List<Transaction> transactions = List.of(transaction);
        when(transactionService.retrieveTransactions(eq(customerId),
                any(Timestamp.class),
                any(Timestamp.class)))
                .thenReturn(transactions);

        Points result = pointsService.getPointsByCustomerId(customerId, 1);
        assertEquals(30L, result.getTotalPoints());
    }

    @Test
    void testPointsCalculationBelow50() {
        setUpForValidTest();
        Long customerId = 4L;
        Transaction transaction1 = new Transaction();
        transaction1.setTransactionAmount(40.0);
        Transaction transaction2 = new Transaction();
        transaction2.setTransactionAmount(20.0);
        List<Transaction> transactions = List.of(transaction1, transaction2);
        when(transactionService.retrieveTransactions(eq(customerId),
                any(Timestamp.class),
                any(Timestamp.class)))
                .thenReturn(transactions);
        Points result = pointsService.getPointsByCustomerId(customerId, 1);
        assertEquals(0L, result.getTotalPoints());
    }

    private void setUpForValidTest() {
        when(customerService.getCustomer(any())).thenReturn(mock(Customer.class));
        when(transactionService.retrieveTransactions(any())).thenReturn(List.of(mock(Transaction.class)));
        when(clock.instant()).thenReturn(LocalDateTime.of(2026, 5, 14, 20, 15).toInstant(ZoneOffset.UTC));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
    }

    private Timestamp getDateBasedOnOffSetDays(int days) {
        return Timestamp.valueOf(LocalDateTime.now(clock).minusDays(days));
    }

    private List<Transaction> createTransactions() {
        return List.of(
                createTransaction(11L, 101L, "2026-04-12", 120.0),
                createTransaction(12L, 101L, "2026-04-01", 85.0),
                createTransaction(13L, 101L, "2026-03-04", 160.0),
                createTransaction(14L, 101L, "2026-03-01", 90.0),
                createTransaction(15L, 101L, "2026-02-04", 120.0),
                createTransaction(16L, 101L, "2026-02-05", 165.0),
                createTransaction(17L, 102L, "2026-04-05", 113.0),
                createTransaction(18L, 102L, "2026-03-27", 80.0),
                createTransaction(19L, 102L, "2026-03-04", 102.0),
                createTransaction(20L, 102L, "2026-03-01", 210.0),
                createTransaction(21L, 102L, "2026-02-27", 130.0),
                createTransaction(22L, 102L, "2026-04-15", 88.0),
                createTransaction(23L, 103L, "2026-04-05", 102.0),
                createTransaction(24L, 103L, "2026-03-27", 84.0),
                createTransaction(25L, 103L, "2026-03-04", 200.0),
                createTransaction(26L, 103L, "2026-03-01", 103.0),
                createTransaction(27L, 103L, "2026-03-27", 500.0),
                createTransaction(28L, 103L, "2026-04-20", 585.0),
                createTransaction(29L, 103L, "2026-03-14", 102.0)
        );
    }

    private Transaction createTransaction(Long transactionId, Long customerId, String date, Double amount) {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(transactionId);
        transaction.setCustomerId(customerId);
        transaction.setTransactionDate(Timestamp.valueOf(date + " 00:00:00"));
        transaction.setTransactionAmount(amount);
        return transaction;
    }

}