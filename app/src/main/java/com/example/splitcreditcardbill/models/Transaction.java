package com.example.splitcreditcardbill.models;


import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;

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

    public boolean nameContains(String name) {
        if (StringUtils.isEmpty(name)) return true;
        return Strings.CI.contains(this.name, name);
    }

    public boolean nameNotContains(String name) {
        if (StringUtils.isEmpty(name)) return true;
        return !nameContains(name);
    }
}