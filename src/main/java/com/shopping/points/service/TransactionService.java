package com.shopping.points.service;

import com.shopping.points.entity.Transaction;

import java.sql.Timestamp;
import java.util.List;

public interface TransactionService {

    Transaction addTransaction(Transaction transaction);

    List<Transaction> retrieveTransactions(Long customerId);

    List<Transaction> retrieveTransactions(Long customerId, Timestamp from, Timestamp to);

}
