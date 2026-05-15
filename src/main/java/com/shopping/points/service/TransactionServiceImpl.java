package com.shopping.points.service;

import com.shopping.points.entity.Transaction;
import com.shopping.points.exception.TransactionsNotFoundException;
import com.shopping.points.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionServiceImpl implements TransactionService {
    @Autowired
    TransactionRepository transactionRepository;

    @Override
    public Transaction addTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    @Override
    public List<Transaction> retrieveTransactions(Long customerId) {
        return Optional.ofNullable(transactionRepository.findAllByCustomerId(customerId))
                .filter(list -> !list.isEmpty())
                .orElseThrow(() -> new TransactionsNotFoundException(customerId));
    }

    @Override
    public List<Transaction> retrieveTransactions(Long customerId, Timestamp from, Timestamp to) {
        return transactionRepository.findAllByCustomerIdAndTransactionDateBetween(customerId, from, to);
    }
}
