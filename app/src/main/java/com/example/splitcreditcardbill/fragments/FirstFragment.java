package com.example.splitcreditcardbill.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.splitcreditcardbill.activities.MainActivity;
import com.example.splitcreditcardbill.adapters.TransactionGroupAdapter;
import com.example.splitcreditcardbill.databinding.FragmentFirstBinding;
import com.example.splitcreditcardbill.models.TransactionGroup;
import com.example.splitcreditcardbill.viewModels.FirebaseViewModel;
import com.example.splitcreditcardbill.viewModels.TransactionGroupViewModel;

import java.util.ArrayList;
import java.util.List;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;

    private TransactionGroupAdapter transactionGroupAdapter;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {

        binding = FragmentFirstBinding.inflate(inflater, container, false);
        MainActivity mainActivity = null;
        if (getActivity() instanceof MainActivity) mainActivity = (MainActivity) getActivity();
        TransactionGroupViewModel transactionGroupViewModel = mainActivity != null ? mainActivity.getTransactionGroupViewModel() : new ViewModelProvider(requireActivity()).get(TransactionGroupViewModel.class);
        transactionGroupViewModel.getSelectedTransactionGroups().observe(getViewLifecycleOwner(), this::onTransactionGroupsUpdated);
        FirebaseViewModel firebaseViewModel = new ViewModelProvider(requireActivity()).get(FirebaseViewModel.class);
        firebaseViewModel.getFirebaseReady().observe(getViewLifecycleOwner(), this::onFirebaseReady);
        binding.transactionRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        transactionGroupAdapter = new TransactionGroupAdapter(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        binding.transactionRecyclerView.setAdapter(transactionGroupAdapter);
        return binding.getRoot();

    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View.OnClickListener uploadClickListener = v ->
                ((MainActivity) requireActivity()).onBtnActionClicked(v);
        binding.navUploadButton.setOnClickListener(uploadClickListener);
        binding.fabUploadButton.setOnClickListener(uploadClickListener);
        binding.fabUploadButton.setOnTouchListener(this::onFabUploadButtonTouch);
    }

    private boolean onFabUploadButtonTouch(View v, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                v.animate().scaleX(0.88f).scaleY(0.88f).setDuration(100).start();
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                v.animate().scaleX(1f).scaleY(1f).setDuration(200).setInterpolator(new OvershootInterpolator()).start();
                break;
        }
        return false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public void onTransactionGroupsUpdated(List<TransactionGroup> transactionGroups) {
        binding.totalSpentValueTextView.setText(String.format("%.02f", transactionGroups.stream().map(TransactionGroup::getTransactionSum).reduce(0d, Double::sum)));
        binding.transactionsValueTextView.setText(String.format("%d", transactionGroups.stream().map(TransactionGroup::getTransactionCount).reduce(0, Integer::sum)));
        transactionGroupAdapter.setTransactionGroups(transactionGroups);
    }

    public void onFirebaseReady(boolean ready) {
        binding.fabUploadButton.setEnabled(ready);
        binding.fabUploadButton.setOnTouchListener(this::onFabUploadButtonTouch);
    }

}
