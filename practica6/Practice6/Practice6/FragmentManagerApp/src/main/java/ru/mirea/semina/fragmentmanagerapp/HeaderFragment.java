package ru.mirea.semina.fragmentmanagerapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

// Первый фрагмент: список стран.
public class HeaderFragment extends Fragment {
    private final String[] countries = {
            "Россия", "Япония", "Италия", "Франция", "Германия", "Бразилия"
    };

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_header, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // requireActivity() даёт обоим фрагментам одну ViewModel.
        ShareViewModel model = new ViewModelProvider(requireActivity())
                .get(ShareViewModel.class);
        ListView list = view.findViewById(R.id.countryList);
        list.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, countries));
        list.setOnItemClickListener((parent, row, position, id) -> {
            model.selectItem(countries[position]);
            ((MainActivity) requireActivity()).openDetails();
        });
    }
}
