package ru.mirea.semina.catworld;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ru.mirea.semina.catworld.domain.models.CatBreed;

// Фрагмент каталога и поиска пород кошек.
public class BreedListFragment extends Fragment {

    // Общая ViewModel приложения.
    private MainViewModel viewModel;

    // Адаптер списка пород.
    private CatBreedAdapter adapter;

    // Полный список пород, полученных из ViewModel.
    private final List<CatBreed> allBreeds = new ArrayList<>();

    // Подключаем разметку фрагмента.
    public BreedListFragment() {
        super(R.layout.fragment_breed_list);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        // Получаем общую ViewModel из MainActivity.
        viewModel = new ViewModelProvider(
                requireActivity(),
                new MainViewModelFactory(requireContext())
        ).get(MainViewModel.class);

        // Находим поле поиска.
        EditText search =
                view.findViewById(R.id.breedSearch);

        // Находим список пород.
        RecyclerView list =
                view.findViewById(R.id.breedsRecyclerView);

        // Находим текст состояния загрузки.
        TextView status =
                view.findViewById(R.id.emptyBreeds);

        // Располагаем карточки вертикально.
        list.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        // Создаём адаптер с обработчиком нажатий.
        adapter = new CatBreedAdapter(breed -> {

            // Сохраняем выбранную породу в ViewModel.
            viewModel.selectBreed(breed);

            // Открываем фрагмент подробной информации.
            getParentFragmentManager()
                    .beginTransaction()
                    .setReorderingAllowed(true)
                    .replace(
                            R.id.fragmentContainer,
                            BreedDetailsFragment.class,
                            null
                    )
                    .addToBackStack("breed_details")
                    .commit();
        });

        // Подключаем адаптер к RecyclerView.
        list.setAdapter(adapter);

        // Наблюдаем за списком пород.
        viewModel.getBreedItems().observe(
                getViewLifecycleOwner(),
                breeds -> {

                    // Обновляем полный список пород.
                    allBreeds.clear();

                    if (breeds != null) {
                        allBreeds.addAll(breeds);
                    }

                    // Учитываем текст, введённый в поиск.
                    filterBreeds(
                            search.getText().toString(),
                            status
                    );
                }
        );

        // Наблюдаем за загрузкой и сетевыми ошибками.
        viewModel.getBreedLoadStatus().observe(
                getViewLifecycleOwner(),
                message -> {

                    if (message != null && !message.isEmpty()) {

                        status.setText(message);

                    } else {

                        filterBreeds(
                                search.getText().toString(),
                                status
                        );
                    }
                }
        );

        // Следим за изменением текста в поле поиска.
        search.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {

                // Обновляем список при вводе каждой буквы.
                filterBreeds(s.toString(), status);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Загружаем породы при первом открытии.
        if (viewModel.getBreedItems().getValue() == null) {

            viewModel.loadBreedItems();
        }
    }

    // Фильтруем список пород по введённому названию.
    private void filterBreeds(
            String query,
            TextView status
    ) {

        // Приводим поисковый запрос к нижнему регистру.
        String searchText = query.trim()
                .toLowerCase(Locale.ROOT);

        // Создаём список подходящих пород.
        List<CatBreed> filteredBreeds = new ArrayList<>();

        // Проверяем название каждой породы.
        for (CatBreed breed : allBreeds) {

            String name = breed.getName()
                    .toLowerCase(Locale.ROOT);

            // Добавляем породу, если название содержит запрос.
            if (name.contains(searchText)) {

                filteredBreeds.add(breed);
            }
        }

        // Передаём результаты поиска адаптеру.
        adapter.setItems(filteredBreeds);

        // Сохраняем сообщение о загрузке или сетевой ошибке.
        String loadStatus =
                viewModel.getBreedLoadStatus().getValue();

        if (loadStatus != null && !loadStatus.isEmpty()) {

            status.setText(loadStatus);

        } else if (filteredBreeds.isEmpty()) {

            // Сообщаем, если подходящих пород нет.
            status.setText("Породы не найдены");

        } else {

            // Показываем количество найденных пород.
            status.setText(
                    "Найдено пород: " + filteredBreeds.size()
            );
        }
    }
}