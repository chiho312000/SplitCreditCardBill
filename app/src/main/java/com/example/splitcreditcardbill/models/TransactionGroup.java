package com.example.splitcreditcardbill.models;

import org.apache.commons.collections4.CollectionUtils;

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

    public Double getTransactionSum() {
        if (CollectionUtils.isEmpty(transactions)) return 0d;
        return transactions.stream().map(Transaction::getAmount).reduce(0d, Double::sum);
    }

    public int getTransactionCount() {
        if (CollectionUtils.isEmpty(transactions)) return 0;
        return transactions.size();
    }

    public int getSectionCount() {
        return getTransactionCount() + 1;
    }
}
