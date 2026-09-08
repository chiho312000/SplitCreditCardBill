package com.example.splitcreditcardbill.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.splitcreditcardbill.R;
import com.example.splitcreditcardbill.adapters.TransactionGroupAdapter;
import com.example.splitcreditcardbill.databinding.FragmentFirstBinding;
import com.example.splitcreditcardbill.models.TransactionGroup;
import com.example.splitcreditcardbill.viewModels.TransactionGroupViewModel;

import java.util.ArrayList;
import java.util.List;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;

    private TransactionGroupViewModel transactionGroupViewModel;

    private TransactionGroupAdapter transactionGroupAdapter;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {

        binding = FragmentFirstBinding.inflate(inflater, container, false);

        transactionGroupViewModel = new ViewModelProvider(requireActivity()).get(TransactionGroupViewModel.class);
        transactionGroupViewModel.getSelectedTransactionGroups().observe(getViewLifecycleOwner(), this::onTransactionGroupsUpdated);
        binding.transactionRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        transactionGroupAdapter = new TransactionGroupAdapter(new ArrayList<>(), new ArrayList<>());
        binding.transactionRecyclerView.setAdapter(transactionGroupAdapter);
        return binding.getRoot();

    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.buttonFirst.setOnClickListener(v ->
                NavHostFragment.findNavController(FirstFragment.this)
                        .navigate(R.id.action_FirstFragment_to_SecondFragment)
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public void onTransactionGroupsUpdated(List<TransactionGroup> transactionGroups) {
        transactionGroupAdapter.setTransactionGroups(transactionGroups);
        transactionGroupAdapter.notifyDataSetChanged();
    }

}