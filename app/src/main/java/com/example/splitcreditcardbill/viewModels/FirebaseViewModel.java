package com.example.splitcreditcardbill.viewModels;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.splitcreditcardbill.models.StatementConfig;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class FirebaseViewModel extends ViewModel {
    private final MutableLiveData<Boolean> firebaseReady = new MutableLiveData<>();
    public void setFirebaseReady(boolean ready) {
        firebaseReady.setValue(ready);
    }
}
