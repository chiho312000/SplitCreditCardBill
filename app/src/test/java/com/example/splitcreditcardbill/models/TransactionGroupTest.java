package com.example.splitcreditcardbill.models;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TransactionGroupTest {

    @Test
    public void getTransactionSum_returnsZero_whenTransactionsIsNull() {
        TransactionGroup group = new TransactionGroup("Jane Doe", null);

        assertEquals(0d, group.getTransactionSum(), 0.0);
    }

    @Test
    public void getTransactionSum_returnsZero_whenTransactionsIsEmpty() {
        TransactionGroup group = new TransactionGroup("Jane Doe", Collections.emptyList());

        assertEquals(0d, group.getTransactionSum(), 0.0);
    }

    @Test
    public void getTransactionSum_addsUpAllTransactionAmounts() {
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction("Coffee Shop", "Jane Doe", 5.25, "Jan 01"));
        transactions.add(new Transaction("Grocery Store", "Jane Doe", 45.99, "Jan 02"));
        transactions.add(new Transaction("Gas Station", "Jane Doe", 30.00, "Jan 03"));
        TransactionGroup group = new TransactionGroup("Jane Doe", transactions);

        assertEquals(81.24, group.getTransactionSum(), 0.001);
    }

    @Test
    public void getTransactionSum_handlesNegativeAmounts() {
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction("Purchase", "Jane Doe", 50.00, "Jan 01"));
        transactions.add(new Transaction("Refund", "Jane Doe", -20.00, "Jan 02"));
        TransactionGroup group = new TransactionGroup("Jane Doe", transactions);

        assertEquals(30.00, group.getTransactionSum(), 0.001);
    }

    @Test
    public void getTransactionCount_returnsZero_whenTransactionsIsNull() {
        TransactionGroup group = new TransactionGroup("Jane Doe", null);

        assertEquals(0, group.getTransactionCount());
    }

    @Test
    public void getTransactionCount_returnsZero_whenTransactionsIsEmpty() {
        TransactionGroup group = new TransactionGroup("Jane Doe", Collections.emptyList());

        assertEquals(0, group.getTransactionCount());
    }

    @Test
    public void getTransactionCount_returnsListSize() {
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(new Transaction("Coffee Shop", "Jane Doe", 5.25, "Jan 01"));
        transactions.add(new Transaction("Grocery Store", "Jane Doe", 45.99, "Jan 02"));
        TransactionGroup group = new TransactionGroup("Jane Doe", transactions);

        assertEquals(2, group.getTransactionCount());
    }
}
