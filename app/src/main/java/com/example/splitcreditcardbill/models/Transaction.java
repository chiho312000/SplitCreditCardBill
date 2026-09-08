package com.example.splitcreditcardbill.models;

import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {
    private String name;
    private String cardHolder;
    private double amount;
    private String date;

    public Transaction(String cardHolder) {
        this.cardHolder = cardHolder;
    }

    public Transaction(double amount) {
        this.amount = amount;
    }
}
