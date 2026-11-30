package ru.mirea.semina.catworld;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

// Фрагмент избранных пород кошек.
public class FavoritesFragment extends Fragment {

    // Общая ViewModel приложения.
    private MainViewModel viewModel;

    // Подключаем разметку избранного.
    public FavoritesFragment() {
        super(R.layout.fragment_favorites);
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

        // Находим список избранных пород.
        RecyclerView list =
                view.findViewById(R.id.favoritesRecyclerView);

        // Находим текст состояния.
        TextView status =
                view.findViewById(R.id.favoritesStatus);

        // Проверяем гостевой режим.
        if (viewModel.isGuest()) {

            list.setVisibility(View.GONE);

            status.setText(
                    "Войдите в аккаунт для просмотра избранного"
            );

            return;
        }

        // Располагаем карточки вертикально.
        list.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        // Используем существующий адаптер пород.
        CatBreedAdapter adapter = new CatBreedAdapter(breed -> {

            // Сохраняем выбранную породу.
            viewModel.selectBreed(breed);

            // Открываем страницу породы.
            getParentFragmentManager()
                    .beginTransaction()
                    .setReorderingAllowed(true)
                    .replace(
                            R.id.fragmentContainer,
                            BreedDetailsFragment.class,
                            null
                    )
                    .addToBackStack("favorite_details")
                    .commit();
        });

        // Подключаем адаптер.
        list.setAdapter(adapter);

        // Наблюдаем за избранными породами.
        viewModel.getFavoriteItems().observe(
                getViewLifecycleOwner(),
                breeds -> {

                    // Передаём породы адаптеру.
                    adapter.setItems(breeds);

                    // Показываем состояние списка.
                    if (breeds == null || breeds.isEmpty()) {

                        status.setText("Избранное пока пусто");

                    } else {

                        status.setText(
                                "Сохранено пород: " + breeds.size()
                        );
                    }
                }
        );

        // Наблюдаем за сообщениями о загрузке.
        viewModel.getFavoriteStatus().observe(
                getViewLifecycleOwner(),
                message -> {

                    if (message != null && !message.isEmpty()) {

                        status.setText(message);

                    } else {

                        // Получаем актуальный список.
                        java.util.List<
                                ru.mirea.semina.catworld.domain.models.CatBreed
                                > breeds =
                                viewModel.getFavoriteItems().getValue();

                        if (breeds == null || breeds.isEmpty()) {

                            status.setText("Избранное пока пусто");

                        } else {

                            status.setText(
                                    "Сохранено пород: " + breeds.size()
                            );
                        }
                    }
                }
        );

        // Загружаем сохранённые породы из Room.
        viewModel.loadFavoriteItems();
    }
}