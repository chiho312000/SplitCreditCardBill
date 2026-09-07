package com.example.splitcreditcardbill.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionGroup {
    private String cardHolder;
    private List<Transaction> transactions;
}
