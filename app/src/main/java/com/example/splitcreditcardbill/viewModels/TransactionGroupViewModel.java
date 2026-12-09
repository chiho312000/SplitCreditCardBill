package com.example.splitcreditcardbill.viewModels;

import android.os.Build;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.splitcreditcardbill.models.Transaction;
import com.example.splitcreditcardbill.models.TransactionGroup;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import lombok.Data;

@Data
public class TransactionGroupViewModel extends ViewModel {
    private List<TransactionGroup> originalGroups = new ArrayList<>();
    private final MutableLiveData<List<TransactionGroup>> selectedTransactionGroups = new MutableLiveData<>();

    public void setSelectedTransactionGroups(List<TransactionGroup> transactionGroups) {
        originalGroups = transactionGroups;
        selectedTransactionGroups.setValue(transactionGroups);
    }

    public void filter(String name) {
        if (originalGroups == null) return;
        List<TransactionGroup> results = new ArrayList<>();
        for (TransactionGroup g: originalGroups) {
            TransactionGroup g2 = new TransactionGroup(g.getCardHolder(), new ArrayList<>());
            List<Transaction> transactions;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                transactions = g.getTransactions().stream().filter(t -> t.nameNotContains(name)).toList();
            } else {
                transactions = g.getTransactions().stream().filter(t -> t.nameNotContains(name)).collect(Collectors.toList());
            }
            g2.setTransactions(transactions);
            results.add(g2);
        }
        selectedTransactionGroups.postValue(results);
    }


}
