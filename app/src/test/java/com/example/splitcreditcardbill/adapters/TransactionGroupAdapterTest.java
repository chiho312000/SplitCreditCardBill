package com.example.splitcreditcardbill.adapters;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.spy;

import com.example.splitcreditcardbill.models.Transaction;
import com.example.splitcreditcardbill.models.TransactionGroup;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class TransactionGroupAdapterTest {

    private TransactionGroup groupWithTransactions(String cardHolder, int transactionCount) {
        List<Transaction> transactions = new ArrayList<>();
        for (int i = 0; i < transactionCount; i++) {
            transactions.add(new Transaction("Merchant " + i, cardHolder, 10.0 + i, "Jan 0" + (i + 1)));
        }
        return new TransactionGroup(cardHolder, transactions);
    }

    /**
     * RecyclerView.Adapter's notify* methods delegate to android.database.Observable, a platform
     * class that is inert under the plain (non-Robolectric) unit test Android stub. A spy with
     * those specific methods stubbed out lets us exercise the adapter's own bookkeeping logic
     * without needing a real RecyclerView attached.
     */
    private TransactionGroupAdapter newAdapter() {
        TransactionGroupAdapter adapter = spy(new TransactionGroupAdapter(new ArrayList<>(), new ArrayList<>(), new ArrayList<>()));
        doNothing().when(adapter).notifyDataSetChanged();
        doNothing().when(adapter).notifyItemRangeInserted(anyInt(), anyInt());
        doNothing().when(adapter).notifyItemRangeRemoved(anyInt(), anyInt());
        return adapter;
    }

    @Test
    public void getItemCount_isZero_forFreshAdapter() {
        TransactionGroupAdapter adapter = newAdapter();

        assertEquals(0, adapter.getItemCount());
    }

    @Test
    public void setTransactionGroups_countsOneHeaderRowPerGroupPlusEachTransaction() {
        TransactionGroupAdapter adapter = newAdapter();
        List<TransactionGroup> groups = List.of(
                groupWithTransactions("John Doe", 3),
                groupWithTransactions("Jane Doe", 2)
        );

        adapter.setTransactionGroups(groups);

        // 2 headers + 3 + 2 transaction rows
        assertEquals(7, adapter.getItemCount());
    }

    @Test
    public void onHeaderClicked_collapsingSection_reducesCountToHeaderOnly() {
        TransactionGroupAdapter adapter = newAdapter();
        adapter.setTransactionGroups(List.of(groupWithTransactions("John Doe", 3)));

        adapter.onHeaderClicked(null, 0);

        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void onHeaderClicked_expandingCollapsedSection_restoresFullCount() {
        TransactionGroupAdapter adapter = newAdapter();
        adapter.setTransactionGroups(List.of(groupWithTransactions("John Doe", 3)));

        adapter.onHeaderClicked(null, 0); // collapse
        adapter.onHeaderClicked(null, 0); // expand

        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void onHeaderClicked_onlyAffectsClickedSection() {
        TransactionGroupAdapter adapter = newAdapter();
        adapter.setTransactionGroups(List.of(
                groupWithTransactions("John Doe", 3),
                groupWithTransactions("Jane Doe", 2)
        ));

        adapter.onHeaderClicked(null, 0); // collapse first section only

        // first section collapses to 1 (header), second section stays at 3 (header + 2 transactions)
        assertEquals(4, adapter.getItemCount());
    }
}
