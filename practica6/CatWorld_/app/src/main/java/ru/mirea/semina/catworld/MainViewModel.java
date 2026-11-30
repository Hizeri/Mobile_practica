package ru.mirea.semina.catworld;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.io.IOException;
import java.net.UnknownHostException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.mirea.semina.catworld.domain.auth.AuthRepository;
import ru.mirea.semina.catworld.domain.auth.usecases.LogoutUserUseCase;
import ru.mirea.semina.catworld.domain.models.CatBreed;
import ru.mirea.semina.catworld.domain.repository.CatRepository;
import ru.mirea.semina.catworld.domain.usecases.DeleteFavoriteUseCase;
import ru.mirea.semina.catworld.domain.usecases.GetCatBreedsUseCase;
import ru.mirea.semina.catworld.domain.usecases.GetCatDetailsUseCase;
import ru.mirea.semina.catworld.domain.usecases.GetFavoritesUseCase;
import ru.mirea.semina.catworld.domain.usecases.RecognizeCatBreedUseCase;
import ru.mirea.semina.catworld.domain.usecases.SaveFavoriteUseCase;
import ru.mirea.semina.catworld.domain.usecases.SearchCatBreedsUseCase;

// Общая ViewModel для Activity и фрагментов CatWorld.
// ViewModel работает с UseCase из модуля domain.
public class MainViewModel extends ViewModel {

    // Сценарии работы приложения.
    private final GetCatBreedsUseCase getBreeds;
    private final SearchCatBreedsUseCase searchBreeds;
    private final GetCatDetailsUseCase getDetails;
    private final SaveFavoriteUseCase saveFavorite;
    private final GetFavoritesUseCase getFavorites;
    private final DeleteFavoriteUseCase deleteFavorite;
    private final RecognizeCatBreedUseCase recognizeBreed;
    private final LogoutUserUseCase logoutUser;

    // Список пород для каталога.
    private final MutableLiveData<List<CatBreed>> breedItems =
            new MutableLiveData<>();

    // Порода, выбранная пользователем.
    private final MutableLiveData<CatBreed> selectedBreed =
            new MutableLiveData<>();

    // Список избранных пород.
    private final MutableLiveData<List<CatBreed>> favoriteItems =
            new MutableLiveData<>();

    // Сообщения о работе с избранным.
    private final MutableLiveData<String> favoriteStatus =
            new MutableLiveData<>("");

    // Состояние загрузки каталога.
    private final MutableLiveData<String> breedLoadStatus =
            new MutableLiveData<>("");

    // Текст результата операций.
    private final MutableLiveData<String> result =
            new MutableLiveData<>("Результат");

    // Первый источник данных: породы из сети.
    private final MutableLiveData<List<CatBreed>> networkBreeds =
            new MutableLiveData<>();

    // Второй источник данных: избранное из Room.
    private final MutableLiveData<List<CatBreed>> databaseFavorites =
            new MutableLiveData<>();

    // Объединение данных сети и базы данных.
    private final MediatorLiveData<String> combinedData =
            new MediatorLiveData<>();

    // Фоновый поток для работы с сетью и базой данных.
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    // Признак гостевого режима.
    private boolean guest;

    // Фабрика передаёт готовые репозитории.
    public MainViewModel(
            CatRepository repository,
            AuthRepository authRepository
    ) {

        // Создаём UseCase на основе репозиториев.
        getBreeds = new GetCatBreedsUseCase(repository);

        searchBreeds = new SearchCatBreedsUseCase(repository);

        getDetails = new GetCatDetailsUseCase(repository);

        saveFavorite = new SaveFavoriteUseCase(repository);

        getFavorites = new GetFavoritesUseCase(repository);

        deleteFavorite = new DeleteFavoriteUseCase(repository);

        recognizeBreed = new RecognizeCatBreedUseCase(repository);

        logoutUser = new LogoutUserUseCase(authRepository);

        // Наблюдаем за изменением данных сети.
        combinedData.addSource(
                networkBreeds,
                breeds -> updateCombined()
        );

        // Наблюдаем за изменением данных базы.
        combinedData.addSource(
                databaseFavorites,
                favorites -> updateCombined()
        );

        Log.d(
                "CatWorldMVVM",
                "MainViewModel created"
        );
    }

    // Возвращаем список пород для каталога.
    public LiveData<List<CatBreed>> getBreedItems() {

        return breedItems;
    }

    // Возвращаем состояние загрузки каталога.
    public LiveData<String> getBreedLoadStatus() {

        return breedLoadStatus;
    }

    // Возвращаем выбранную породу.
    public LiveData<CatBreed> getSelectedBreed() {

        return selectedBreed;
    }

    // Сохраняем породу, выбранную пользователем.
    public void selectBreed(CatBreed breed) {

        // Очищаем сообщение предыдущей операции.
        favoriteStatus.setValue("");

        // Передаём выбранную породу во фрагмент.
        selectedBreed.setValue(breed);
    }

    // Возвращаем список избранного.
    public LiveData<List<CatBreed>> getFavoriteItems() {

        return favoriteItems;
    }

    // Возвращаем сообщения о работе с избранным.
    public LiveData<String> getFavoriteStatus() {

        return favoriteStatus;
    }

    // Возвращаем результат операций.
    public LiveData<String> getResult() {

        return result;
    }

    // Возвращаем объединённые данные сети и базы.
    public LiveData<String> getCombinedData() {

        return combinedData;
    }

    // Сохраняем информацию о гостевом режиме.
    public void setGuest(boolean guest) {

        this.guest = guest;

        // Гостю недоступны данные избранного.
        if (guest) {

            favoriteItems.setValue(
                    Collections.emptyList()
            );

            databaseFavorites.setValue(
                    Collections.emptyList()
            );
        }
    }

    // Проверяем, является ли пользователь гостем.
    public boolean isGuest() {

        return guest;
    }

    // Загружаем породы кошек из сети.
    public void loadBreedItems() {

        // Показываем начало загрузки.
        breedLoadStatus.setValue(
                "Загружаем породы кошек..."
        );

        // Выполняем запрос в фоновом потоке.
        executor.execute(() -> {

            try {

                // Получаем породы через UseCase.
                List<CatBreed> breeds =
                        getBreeds.execute();

                // Проверяем полученные данные.
                if (breeds == null || breeds.isEmpty()) {

                    breedItems.postValue(
                            Collections.emptyList()
                    );

                    breedLoadStatus.postValue(
                            "Породы не найдены"
                    );

                    return;
                }

                // Передаём список пород во фрагмент.
                breedItems.postValue(breeds);

                // Обновляем данные сетевого источника.
                networkBreeds.postValue(breeds);

                // Очищаем сообщение о загрузке.
                breedLoadStatus.postValue("");

            } catch (Exception e) {

                // Записываем ошибку в Logcat.
                Log.e(
                        "CatWorldMVVM",
                        "Ошибка загрузки пород",
                        e
                );

                // Очищаем список пород.
                breedItems.postValue(
                        Collections.emptyList()
                );

                // Показываем понятное сообщение.
                breedLoadStatus.postValue(
                        getErrorMessage(e)
                );
            }
        });
    }

    // Загружаем избранные породы из Room.
    public void loadFavoriteItems() {

        // Проверяем гостевой режим.
        if (guest) {

            favoriteItems.setValue(
                    Collections.emptyList()
            );

            favoriteStatus.setValue(
                    "Войдите в аккаунт для просмотра избранного"
            );

            return;
        }

        // Показываем состояние загрузки.
        favoriteStatus.setValue(
                "Загружаем избранное..."
        );

        // Работаем с базой в фоновом потоке.
        executor.execute(() -> {

            try {

                // Получаем сохранённые породы.
                updateFavoriteItems();

                // Завершаем загрузку.
                favoriteStatus.postValue("");

            } catch (Exception e) {

                Log.e(
                        "CatWorldMVVM",
                        "Ошибка загрузки избранного",
                        e
                );

                favoriteStatus.postValue(
                        "Не удалось загрузить избранное"
                );
            }
        });
    }

    // Обновляем список избранных пород.
    private void updateFavoriteItems() {

        // Получаем данные из Room через UseCase.
        List<CatBreed> savedBreeds =
                getFavorites.execute();

        // Проверяем наличие данных.
        if (savedBreeds == null) {

            savedBreeds = Collections.emptyList();
        }

        // Передаём данные базы в MediatorLiveData.
        databaseFavorites.postValue(savedBreeds);

        // Получаем список пород из каталога.
        List<CatBreed> catalog =
                breedItems.getValue();

        // Создаём список для отображения.
        List<CatBreed> displayBreeds =
                new ArrayList<>();

        // Перебираем сохранённые породы.
        for (CatBreed savedBreed : savedBreeds) {

            CatBreed displayBreed = savedBreed;

            // Проверяем наличие породы в каталоге.
            if (catalog != null) {

                for (CatBreed networkBreed : catalog) {

                    // Сравниваем идентификаторы пород.
                    if (networkBreed.getId()
                            == savedBreed.getId()) {

                        // Используем объект из каталога,
                        // содержащий ссылку на фотографию.
                        displayBreed = networkBreed;

                        break;
                    }
                }
            }

            // Добавляем породу в список отображения.
            displayBreeds.add(displayBreed);
        }

        // Передаём список во фрагмент избранного.
        favoriteItems.postValue(displayBreeds);
    }

    // Добавляем выбранную породу в избранное.
    public void addSelectedFavorite() {

        // Гостю недоступно добавление в избранное.
        if (guest) {

            favoriteStatus.setValue(
                    "Для добавления войдите в аккаунт"
            );

            return;
        }

        // Получаем выбранную породу.
        CatBreed breed = selectedBreed.getValue();

        // Проверяем наличие выбранной породы.
        if (breed == null) {

            favoriteStatus.setValue(
                    "Порода не выбрана"
            );

            return;
        }

        // Сохраняем породу в фоновом потоке.
        executor.execute(() -> {

            try {

                // Сохраняем породу через UseCase.
                boolean saved =
                        saveFavorite.execute(breed);

                // Обновляем список избранного.
                updateFavoriteItems();

                // Показываем результат сохранения.
                favoriteStatus.postValue(
                        saved
                                ? "Порода добавлена в избранное"
                                : "Порода уже находится в избранном"
                );

            } catch (Exception e) {

                Log.e(
                        "CatWorldMVVM",
                        "Ошибка сохранения породы",
                        e
                );

                favoriteStatus.postValue(
                        "Не удалось добавить породу"
                );
            }
        });
    }

    // Удаляем выбранную породу из избранного.
    public void removeSelectedFavorite() {

        // Гостю недоступно удаление.
        if (guest) {

            favoriteStatus.setValue(
                    "Для удаления войдите в аккаунт"
            );

            return;
        }

        // Получаем выбранную породу.
        CatBreed breed = selectedBreed.getValue();

        // Проверяем наличие выбранной породы.
        if (breed == null) {

            favoriteStatus.setValue(
                    "Порода не выбрана"
            );

            return;
        }

        // Выполняем удаление в фоновом потоке.
        executor.execute(() -> {

            try {

                // Удаляем породу по её идентификатору.
                boolean deleted =
                        deleteFavorite.execute(
                                breed.getId()
                        );

                // Обновляем список избранного.
                updateFavoriteItems();

                // Показываем результат удаления.
                favoriteStatus.postValue(
                        deleted
                                ? "Порода удалена из избранного"
                                : "Породы нет в избранном"
                );

            } catch (Exception e) {

                Log.e(
                        "CatWorldMVVM",
                        "Ошибка удаления породы",
                        e
                );

                favoriteStatus.postValue(
                        "Не удалось удалить породу"
                );
            }
        });
    }

    // Преобразуем ошибки в понятные сообщения.
    private String getErrorMessage(Exception e) {

        // Проверяем основную и вложенные ошибки.
        Throwable cause = e;

        while (cause != null) {

            // Нет подключения к серверу.
            if (cause instanceof UnknownHostException) {

                return "Нет подключения к интернету. "
                        + "Проверьте сеть.";
            }

            // Сервер слишком долго отвечает.
            if (cause instanceof SocketTimeoutException) {

                return "Сервер долго не отвечает. "
                        + "Попробуйте позже.";
            }

            // Ошибка передачи данных.
            if (cause instanceof IOException) {

                return "Ошибка соединения с сервером.";
            }

            // Переходим к вложенной причине ошибки.
            cause = cause.getCause();
        }

        return "Не удалось загрузить данные. "
                + "Попробуйте ещё раз.";
    }

    // Общий метод выполнения фоновых операций.
    private void work(Runnable action) {

        executor.execute(() -> {

            try {

                action.run();

            } catch (Exception e) {

                Log.e(
                        "CatWorldMVVM",
                        "Data error",
                        e
                );

                result.postValue(
                        getErrorMessage(e)
                );
            }
        });
    }

    // Показываем названия всех пород.
    public void showBreeds() {

        work(() -> {

            List<CatBreed> breeds =
                    getBreeds.execute();

            result.postValue(
                    names(breeds, "Пород пока нет")
            );

            networkBreeds.postValue(breeds);
        });
    }

    // Поиск породы по названию.
    public void search(String query) {

        // Проверяем поисковый запрос.
        if (query == null || query.trim().isEmpty()) {

            result.setValue(
                    "Введите название породы"
            );

            return;
        }

        work(() -> {

            List<CatBreed> breeds =
                    searchBreeds.execute(query.trim());

            result.postValue(
                    names(breeds, "Порода не найдена")
            );
        });
    }

    // Показываем информацию о бенгальской кошке.
    public void showDetails() {

        work(() -> {

            CatBreed breed =
                    getDetails.execute(5);

            if (breed == null) {

                result.postValue(
                        "Порода не найдена"
                );

                return;
            }

            result.postValue(
                    "Порода: " + breed.getName()
                            + "\n\nОписание: "
                            + breed.getDescription()
            );
        });
    }

    // Добавление бенгальской кошки.
    // Метод сохранён из предыдущих практических.
    public void addFavorite() {

        if (guest) {

            result.setValue(
                    "Для добавления войдите в аккаунт"
            );

            return;
        }

        work(() -> {

            CatBreed breed =
                    getDetails.execute(5);

            if (breed == null) {

                result.postValue(
                        "Порода не найдена"
                );

                return;
            }

            boolean saved =
                    saveFavorite.execute(breed);

            result.postValue(
                    saved
                            ? "Порода добавлена в избранное"
                            : "Порода уже находится в избранном"
            );

            updateFavoriteItems();
        });
    }

    // Показываем избранные породы в текстовом виде.
    public void showFavorites() {

        if (guest) {

            result.setValue(
                    "Для просмотра войдите в аккаунт"
            );

            return;
        }

        work(() -> {

            List<CatBreed> breeds =
                    getFavorites.execute();

            result.postValue(
                    breeds == null || breeds.isEmpty()
                            ? "Избранное пусто"
                            : "Избранное:\n"
                              + names(breeds, "")
            );

            databaseFavorites.postValue(breeds);
        });
    }

    // Удаление бенгальской кошки.
    // Метод сохранён из предыдущих практических.
    public void removeFavorite() {

        if (guest) {

            result.setValue(
                    "Для удаления войдите в аккаунт"
            );

            return;
        }

        work(() -> {

            boolean deleted =
                    deleteFavorite.execute(5);

            result.postValue(
                    deleted
                            ? "Порода удалена из избранного"
                            : "Породы нет в избранном"
            );

            updateFavoriteItems();
        });
    }

    // Распознавание породы кошки.
    public void recognize() {

        work(() -> {

            // Учебная заглушка распознавания.
            // TensorFlow Lite пока не подключён.
            CatBreed breed =
                    recognizeBreed.execute(
                            "cat_photo.jpg"
                    );

            result.postValue(
                    breed == null
                            ? "Не удалось распознать породу"
                            : "Распознанная порода: "
                              + breed.getName()
            );
        });
    }

    // Обновляем информацию о сети и базе данных.
    public void refreshCombinedData() {

        work(() -> {

            // Получаем данные из сети.
            networkBreeds.postValue(
                    getBreeds.execute()
            );

            // Гостю недоступно избранное.
            if (guest) {

                databaseFavorites.postValue(
                        Collections.emptyList()
                );

            } else {

                // Получаем данные из Room.
                databaseFavorites.postValue(
                        getFavorites.execute()
                );
            }
        });
    }

    // Объединяем данные сети и базы.
    private void updateCombined() {

        List<CatBreed> network =
                networkBreeds.getValue();

        List<CatBreed> local =
                databaseFavorites.getValue();

        // Ожидаем данные обоих источников.
        if (network == null || local == null) {

            combinedData.setValue(
                    "Загружаем данные сети и базы..."
            );

            return;
        }

        // Формируем общую информацию.
        combinedData.setValue(
                "Источник пород: "
                        + network.size()
                        + " пород\n"
                        + "Room: "
                        + local.size()
                        + " в избранном\n\n"
                        + "Породы: "
                        + names(network, "Нет данных")
                        + "\nИзбранное из БД: "
                        + names(local, "пусто")
        );
    }

    // Преобразуем список пород в текст.
    private String names(
            List<CatBreed> breeds,
            String emptyText
    ) {

        if (breeds == null || breeds.isEmpty()) {

            return emptyText;
        }

        StringBuilder text =
                new StringBuilder();

        // Добавляем название каждой породы.
        for (CatBreed breed : breeds) {

            text.append(
                    breed.getName()
            ).append("\n");
        }

        return text.toString();
    }

    // Выход из аккаунта.
    public void logout() {

        // Для гостя выход из Firebase не требуется.
        if (!guest) {

            logoutUser.execute();
        }

        // Очищаем данные выбранной породы и избранного.
        selectedBreed.setValue(null);

        favoriteItems.setValue(
                Collections.emptyList()
        );

        databaseFavorites.setValue(
                Collections.emptyList()
        );

        favoriteStatus.setValue("");
    }

    // Освобождаем ресурсы при уничтожении ViewModel.
    @Override
    protected void onCleared() {

        // Завершаем работу фонового потока.
        executor.shutdown();

        Log.d(
                "CatWorldMVVM",
                "MainViewModel cleared"
        );

        super.onCleared();
    }
}