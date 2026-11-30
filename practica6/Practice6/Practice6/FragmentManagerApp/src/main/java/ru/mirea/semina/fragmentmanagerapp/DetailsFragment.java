package ru.mirea.semina.fragmentmanagerapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import java.util.HashMap;
import java.util.Map;

// Второй фрагмент: подробная информация о выбранной стране.
public class DetailsFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView title = view.findViewById(R.id.countryTitle);
        TextView description = view.findViewById(R.id.countryDescription);
        ShareViewModel model = new ViewModelProvider(requireActivity())
                .get(ShareViewModel.class);

        // Обновляем интерфейс при изменении LiveData.
        model.getSelectedItem().observe(getViewLifecycleOwner(), country -> {
            title.setText(country);
            description.setText(getCountryDescription(country));
        });
        view.findViewById(R.id.backToList).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());
    }

    private String getCountryDescription(String country) {
        Map<String, String> info = new HashMap<>();
        info.put("Россия", "Столица: Москва. Страна расположена в Европе и Азии.");
        info.put("Япония", "Столица: Токио. Островное государство в Восточной Азии.");
        info.put("Италия", "Столица: Рим. Государство на юге Европы.");
        info.put("Франция", "Столица: Париж. Государство в Западной Европе.");
        info.put("Германия", "Столица: Берлин. Государство в Центральной Европе.");
        info.put("Бразилия", "Столица: Бразилиа. Государство в Южной Америке.");
        String description = info.get(country);
        return description == null ? "Информация отсутствует." : description;
    }
}
