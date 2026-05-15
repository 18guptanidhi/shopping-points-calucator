package com.shopping.points.controller;

import com.shopping.points.entity.Transaction;
import com.shopping.points.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class TransactionController {

    @Autowired
    TransactionService transactionService;

    @PostMapping(value = "transaction")
    public ResponseEntity<Transaction> addTransaction(@RequestBody Transaction transaction) {
        return new ResponseEntity<>(transactionService.addTransaction(transaction), HttpStatus.CREATED);
    }

    @GetMapping(value = "/{customerId}/transactions", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Transaction>> getAllTransactions(@PathVariable("customerId") Long customerId) {
        return new ResponseEntity<>(transactionService.retrieveTransactions(customerId), HttpStatus.OK);
    }

}
