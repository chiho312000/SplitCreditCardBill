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

    public Transaction(String cardHolder, double amount) {
        this.cardHolder = cardHolder;
        this.amount = amount;
    }
}
