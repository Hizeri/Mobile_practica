package ru.mirea.semina.fragmentmanagerapp;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

// Общая ViewModel для списка и экрана подробностей.
public class ShareViewModel extends ViewModel {
    private final MutableLiveData<String> selectedItem = new MutableLiveData<>();

    public void selectItem(String country) {
        selectedItem.setValue(country);
    }
    public LiveData<String> getSelectedItem() {
        return selectedItem;
    }
}
