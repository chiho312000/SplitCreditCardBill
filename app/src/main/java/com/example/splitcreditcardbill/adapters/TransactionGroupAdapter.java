package com.example.splitcreditcardbill.adapters;

import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.splitcreditcardbill.databinding.TransactionItemViewBinding;
import com.example.splitcreditcardbill.models.Transaction;
import com.example.splitcreditcardbill.models.TransactionGroup;
import com.example.splitcreditcardbill.utils.Constants;

import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor()
public class TransactionGroupAdapter extends RecyclerView.Adapter<TransactionGroupAdapter.TransactionGroupViewHolder> {

    List<TransactionGroup> transactionGroups;

    List<Integer> sectionCount;
    List<Boolean> sectionVisible;

    public void setTransactionGroups(List<TransactionGroup> transactionGroups) {
        int total = 0;
        if (CollectionUtils.isNotEmpty(sectionCount)) {
            notifyItemRangeRemoved(0, sectionCount.stream().reduce(0, Integer::sum));
        }
        this.transactionGroups = transactionGroups;
        sectionCount = new ArrayList<>();
        sectionVisible = new ArrayList<>();
        for (TransactionGroup group: transactionGroups) {
            total += 1;
            sectionCount.add(1);
            sectionVisible.add(false);
        }
        notifyItemRangeInserted(0, total);
    }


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
            p -= sectionCount.get(section);
            section++;
        }
        final int s = section;
        holder.viewBinding.headerView.setOnClickListener(v -> this.onHeaderClicked(v, s));

        if (p == 0) { // header
            holder.onUpdateItemView(new Transaction(transactionGroups.get(section).getCardHolder(), transactionGroups.get(section).getTransactionSum()), Constants.VIEW_TYPE.HEADER);
        } else {
            holder.onUpdateItemView(transactionGroups.get(section).getTransactions().get(p - 1), Constants.VIEW_TYPE.CONTENT);
        }
    }

    @Override
    public int getItemCount() {
//        return sectionCount.stream().reduce(0, Integer::sum);
        return IntStream.range(0, sectionCount.size()).map(j -> sectionVisible.get(j) ? sectionCount.get(j) : 1).reduce(0, Integer::sum);
    }

    public void onHeaderClicked(View btn, int section) {
        int headerPosition = 0;
        for (int i = 0; i < section; i++) {
            headerPosition += sectionCount.get(i);
        }

        boolean expanding = !sectionVisible.get(section);
        sectionVisible.set(section, expanding);

        int transactionCount = transactionGroups.get(section).getTransactions().size();
        if (expanding) {
            sectionCount.set(section, transactionCount + 1);
            notifyItemRangeInserted(headerPosition + 1, transactionCount);
        } else {
            sectionCount.set(section, 1);
            notifyItemRangeRemoved(headerPosition + 1, transactionCount);
        }
    }

    public static class TransactionGroupViewHolder extends RecyclerView.ViewHolder {

        private Constants.VIEW_TYPE viewType;
        private Transaction transaction;
        private final TransactionItemViewBinding viewBinding;

        public TransactionGroupViewHolder(@NonNull TransactionItemViewBinding viewBinding) {
            super(viewBinding.getRoot());
            this.viewBinding = viewBinding;
        }

        public void updateView() {
            switch (viewType) {
                case HEADER -> {
                    viewBinding.contentView.setVisibility(View.INVISIBLE);
                    viewBinding.headerView.setVisibility(View.VISIBLE);
                    viewBinding.headerTextView.setText(transaction.getCardHolder());
                    viewBinding.summaryTextView.setText(String.format("Sub Total: $%.02f", transaction.getAmount()));
                }
                case CONTENT -> {
                    viewBinding.headerView.setVisibility(View.INVISIBLE);
                    viewBinding.contentView.setVisibility(View.VISIBLE);

                    viewBinding.nameTextView.setText(transaction.getName());
                    viewBinding.dateTextView.setText(transaction.getDate());
                    viewBinding.amountTextView.setText(String.format("%.02f", transaction.getAmount()));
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
