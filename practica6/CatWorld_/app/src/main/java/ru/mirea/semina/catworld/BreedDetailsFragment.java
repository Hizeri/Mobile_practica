package ru.mirea.semina.catworld;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.squareup.picasso.Picasso;

// Фрагмент подробной информации о породе.
public class BreedDetailsFragment extends Fragment {

    // Общая ViewModel приложения.
    private MainViewModel viewModel;

    // Подключаем разметку страницы породы.
    public BreedDetailsFragment() {
        super(R.layout.fragment_breed_details);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {

        super.onViewCreated(view, savedInstanceState);

        // Получаем общую ViewModel.
        viewModel = new ViewModelProvider(
                requireActivity(),
                new MainViewModelFactory(requireContext())
        ).get(MainViewModel.class);

        // Находим фотографию.
        ImageView breedImage =
                view.findViewById(R.id.detailsBreedImage);

        // Находим название.
        TextView breedName =
                view.findViewById(R.id.detailsBreedName);

        // Находим описание.
        TextView breedDescription =
                view.findViewById(R.id.detailsBreedDescription);

        // Находим кнопку возвращения.
        Button backButton =
                view.findViewById(R.id.detailsBackButton);

        // Находим кнопку добавления в избранное.
        Button addButton =
                view.findViewById(R.id.detailsAddFavorite);

        // Находим кнопку удаления из избранного.
        Button removeButton =
                view.findViewById(R.id.detailsRemoveFavorite);

        // Находим текст результата операции.
        TextView favoriteStatus =
                view.findViewById(R.id.detailsFavoriteStatus);

        // Проверяем гостевой режим.
        if (viewModel.isGuest()) {

            // Скрываем кнопки работы с избранным.
            addButton.setVisibility(View.GONE);

            removeButton.setVisibility(View.GONE);

            favoriteStatus.setVisibility(View.GONE);
        }

        // Пока порода не получена, кнопки недоступны.
        addButton.setEnabled(false);

        removeButton.setEnabled(false);

        // Наблюдаем за выбранной породой.
        viewModel.getSelectedBreed().observe(
                getViewLifecycleOwner(),
                breed -> {

                    if (breed == null) {

                        breedName.setText("Порода не выбрана");

                        addButton.setEnabled(false);

                        removeButton.setEnabled(false);

                        return;
                    }

                    // Показываем название и описание.
                    breedName.setText(breed.getName());

                    breedDescription.setText(
                            breed.getDescription()
                    );

                    // Получаем ссылку на фотографию.
                    String imageUrl = breed.getImageUrl();

                    // Отменяем предыдущую загрузку.
                    Picasso.get().cancelRequest(breedImage);

                    // Очищаем старое изображение.
                    breedImage.setImageDrawable(null);

                    // Загружаем фотографию из интернета.
                    if (imageUrl != null
                            && !imageUrl.trim().isEmpty()) {

                        Picasso.get()
                                .load(imageUrl.trim())
                                .noPlaceholder()
                                .into(breedImage);
                    }

                    // Описание фотографии для доступности.
                    breedImage.setContentDescription(
                            "Фотография породы " + breed.getName()
                    );

                    // Разрешаем операции с выбранной породой.
                    addButton.setEnabled(!viewModel.isGuest());

                    removeButton.setEnabled(!viewModel.isGuest());
                }
        );

        // Добавляем выбранную породу в Room.
        addButton.setOnClickListener(v -> {

            viewModel.addSelectedFavorite();
        });

        // Удаляем выбранную породу из Room.
        removeButton.setOnClickListener(v -> {

            viewModel.removeSelectedFavorite();
        });

        // Наблюдаем за результатом операций.
        viewModel.getFavoriteStatus().observe(
                getViewLifecycleOwner(),
                message -> {

                    favoriteStatus.setText(message);
                }
        );

        // Возвращаемся к предыдущему фрагменту.
        backButton.setOnClickListener(v -> {

            getParentFragmentManager().popBackStack();
        });
    }

    // Отменяем загрузку при уничтожении View.
    @Override
    public void onDestroyView() {

        View view = getView();

        if (view != null) {

            ImageView breedImage =
                    view.findViewById(R.id.detailsBreedImage);

            Picasso.get().cancelRequest(breedImage);
        }

        super.onDestroyView();
    }
}