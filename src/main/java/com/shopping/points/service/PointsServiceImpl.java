package com.shopping.points.service;

import com.shopping.points.constants.Constants;
import com.shopping.points.entity.Transaction;
import com.shopping.points.exception.InvalidMonthException;
import com.shopping.points.model.Points;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PointsServiceImpl implements PointsService {

    @Autowired
    CustomerServiceImpl customerService;
    @Autowired
    TransactionServiceImpl transactionService;

    @Autowired
    Clock clock;

    @Override
    public Points getPointsByCustomerId(Long customerId, int months) {
        validateMonthValue(months);
        validCustomer(customerId);
        checkTransactions(customerId);
        Points customerPoints = new Points();
        customerPoints.setCustomerId(customerId);
        customerPoints.setLastMonthsPoints(new LinkedHashMap<>());
        calculatePointsRecursively(customerId, months, customerPoints.getLastMonthsPoints());
        customerPoints.setTotalPoints(customerPoints.getLastMonthsPoints().values().stream().reduce(0L, Long::sum));
        return customerPoints;
    }

    private void checkTransactions(Long customerId) {
        transactionService.retrieveTransactions(customerId);
    }

    private void validCustomer(Long customerId) {
        customerService.getCustomer(customerId);
    }

    private void validateMonthValue(int months) {
        if (months <= 0 || months > 12) {
            throw new InvalidMonthException(months);
        }
    }

    private void calculatePointsRecursively(Long customerId, int months, Map<String, Long> lastMonthsPoints) {
        if (months == 1) {
            Timestamp lastperiodTimestamp = getDateBasedOnOffSetDays(months * Constants.daysInMonths);
            List<Transaction> transactions = transactionService.retrieveTransactions(
                    customerId, lastperiodTimestamp, getDateBasedOnOffSetDays(0));
            lastMonthsPoints.put("Last Month : " + months, getPointsPerMonth(transactions));
        } else {
            Timestamp lastperiodTimestamp = getDateBasedOnOffSetDays((months - 1) * Constants.daysInMonths);
            Timestamp periodTimestamp = getDateBasedOnOffSetDays(months * Constants.daysInMonths);
            List<Transaction> transactions = transactionService.retrieveTransactions(customerId, periodTimestamp,
                    lastperiodTimestamp);
            calculatePointsRecursively(customerId, months - 1, lastMonthsPoints);
            lastMonthsPoints.put("Last Month : " + months, getPointsPerMonth(transactions));
        }
    }

    private Long getPointsPerMonth(List<Transaction> transactions) {
        return transactions.stream().map(this::calculatePoints).mapToLong(r -> r).sum();
    }

    private Long calculatePoints(Transaction t) {
        if (t.getTransactionAmount() > Constants.firstPointsLimit && t.getTransactionAmount() <= Constants.secondPointsLimit) {
            return Math.round(t.getTransactionAmount() - Constants.firstPointsLimit);
        } else if (t.getTransactionAmount() > Constants.secondPointsLimit) {
            return Math.round(t.getTransactionAmount() - Constants.secondPointsLimit) * 2
                    + (Constants.secondPointsLimit - Constants.firstPointsLimit);
        } else
            return 0L;

    }

    private Timestamp getDateBasedOnOffSetDays(int days) {
        return Timestamp.valueOf(LocalDateTime.now(clock).minusDays(days));
    }

}
