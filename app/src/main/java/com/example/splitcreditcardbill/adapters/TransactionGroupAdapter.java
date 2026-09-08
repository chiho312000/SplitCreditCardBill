package com.example.splitcreditcardbill.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.splitcreditcardbill.databinding.ContentMainBinding;
import com.example.splitcreditcardbill.databinding.TransactionItemViewBinding;
import com.example.splitcreditcardbill.models.Transaction;
import com.example.splitcreditcardbill.models.TransactionGroup;
import com.example.splitcreditcardbill.utils.Constants;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor()
public class TransactionGroupAdapter extends RecyclerView.Adapter<TransactionGroupAdapter.TransactionGroupViewHolder> {

    List<TransactionGroup> transactionGroups;

    List<Integer> sectionCount;


    @NonNull
    @Override
    public TransactionGroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TransactionItemViewBinding binding =  TransactionItemViewBinding.inflate(LayoutInflater.from(parent.getContext()));
        return new TransactionGroupViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionGroupViewHolder holder, int position) {
        int section = 0;
        int p = position;
        while (p >= sectionCount.get(section)) {
            p -= sectionCount.get(section++);
        }

        if (p == 0) { // header
            holder.onUpdateItemView(new Transaction(transactionGroups.get(section).getCardHolder()), Constants.VIEW_TYPE.HEADER);
        } else if (p == sectionCount.get(section) - 1) { // summary
            holder.onUpdateItemView(new Transaction(transactionGroups.get(section).getTransactionSum()), Constants.VIEW_TYPE.SUMMARY);
        } else {
            holder.onUpdateItemView(transactionGroups.get(section).getTransactions().get(p - 1), Constants.VIEW_TYPE.CONTENT);
        }
    }

    @Override
    public int getItemCount() {
        sectionCount = new ArrayList<>();
        int count = 0;
        for (TransactionGroup group: transactionGroups) {
            sectionCount.add(group.getTransactions().size() + 2);
            count += group.getTransactions().size() + 2;
        }
        return count;
    }

    public static class TransactionGroupViewHolder extends RecyclerView.ViewHolder {

        private Constants.VIEW_TYPE viewType;
        private Transaction transaction;
        private TransactionItemViewBinding viewBinding;

        public TransactionGroupViewHolder(@NonNull TransactionItemViewBinding viewBinding) {
            super(viewBinding.getRoot());
            this.viewBinding = viewBinding;
        }

        public void updateView() {
            switch (viewType) {
                case HEADER -> {
                    viewBinding.contentView.setVisibility(View.INVISIBLE);
                    viewBinding.headerView.setVisibility(View.VISIBLE);
                    viewBinding.summaryView.setVisibility(View.INVISIBLE);
                    viewBinding.headerTextView.setText(transaction.getCardHolder());
                }
                case CONTENT -> {
                    viewBinding.headerView.setVisibility(View.INVISIBLE);
                    viewBinding.contentView.setVisibility(View.VISIBLE);
                    viewBinding.summaryView.setVisibility(View.INVISIBLE);

                    viewBinding.nameTextView.setText(transaction.getName());
                    viewBinding.dateTextView.setText(transaction.getDate());
                    viewBinding.amountTextView.setText(String.format("%.02f", transaction.getAmount()));
                }
                case SUMMARY -> {
                    viewBinding.contentView.setVisibility(View.INVISIBLE);
                    viewBinding.headerView.setVisibility(View.INVISIBLE);
                    viewBinding.summaryView.setVisibility(View.VISIBLE);
                    viewBinding.summaryTextView.setText(String.format("%.02f", transaction.getAmount()));
                }
            }
        }

        public void onUpdateItemView(Transaction transaction, Constants.VIEW_TYPE viewType) {
            this.viewType = viewType;
            this.transaction = transaction;
            updateView();
        }


    }
}
