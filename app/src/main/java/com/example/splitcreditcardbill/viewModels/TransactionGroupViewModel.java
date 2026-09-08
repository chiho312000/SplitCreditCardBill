package com.example.splitcreditcardbill.viewModels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.splitcreditcardbill.models.TransactionGroup;

import java.util.List;

import lombok.Data;

@Data
public class TransactionGroupViewModel extends ViewModel {

    private final MutableLiveData<List<TransactionGroup>> selectedTransactionGroups = new MutableLiveData<>();

    public void setSelectedTransactionGroups(List<TransactionGroup> transactionGroups) {
        selectedTransactionGroups.setValue(transactionGroups);
    }


}
