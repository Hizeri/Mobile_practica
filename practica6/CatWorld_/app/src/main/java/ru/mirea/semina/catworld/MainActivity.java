package ru.mirea.semina.catworld;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

// Главная Activity управляет фрагментами и навигацией.
public class MainActivity extends AppCompatActivity {

    // Общая ViewModel для всех фрагментов.
    private MainViewModel viewModel;

    // Кнопки нижнего меню.
    private TextView buttonHome;
    private TextView buttonFavorites;
    private TextView buttonProfile;

    // Идентификаторы разделов приложения.
    private static final int NAV_HOME = 0;
    private static final int NAV_FAVORITES = 1;
    private static final int NAV_PROFILE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // Подключаем разметку главного экрана.
        setContentView(R.layout.activity_main);

        // Учитываем системные панели Android.
        View root = findViewById(R.id.mainRoot);

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (v, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            bars.bottom
                    );

                    return insets;
                }
        );

        // Создаём общую ViewModel.
        viewModel = new ViewModelProvider(
                this,
                new MainViewModelFactory(this)
        ).get(MainViewModel.class);

        // Получаем информацию о гостевом режиме.
        boolean guest = getIntent().getBooleanExtra(
                "IS_GUEST",
                false
        );

        // Передаём информацию во ViewModel.
        viewModel.setGuest(guest);

        // Находим кнопки нижнего меню.
        buttonHome = findViewById(
                R.id.buttonNavHome
        );

        buttonFavorites = findViewById(
                R.id.buttonNavFavorites
        );

        buttonProfile = findViewById(
                R.id.buttonNavProfile
        );

        // Гостю недоступен раздел избранного.
        if (guest) {

            buttonFavorites.setVisibility(View.GONE);
        }

        // Открываем каталог пород.
        buttonHome.setOnClickListener(v -> {

            openFragment(new BreedListFragment());

            selectNavigation(NAV_HOME);
        });

        // Открываем список избранных пород.
        buttonFavorites.setOnClickListener(v -> {

            // Проверяем права пользователя.
            if (!viewModel.isGuest()) {

                openFragment(new FavoritesFragment());

                selectNavigation(NAV_FAVORITES);
            }
        });

        // Открываем профиль пользователя.
        buttonProfile.setOnClickListener(v -> {

            openFragment(new ProfileFragment());

            selectNavigation(NAV_PROFILE);
        });

        // При первом запуске открываем каталог.
        if (savedInstanceState == null) {

            openFragment(new BreedListFragment());

            selectNavigation(NAV_HOME);

        } else {

            // Получаем восстановленный фрагмент.
            Fragment currentFragment =
                    getSupportFragmentManager()
                            .findFragmentById(
                                    R.id.fragmentContainer
                            );

            // Восстанавливаем активный раздел меню.
            if (currentFragment instanceof ProfileFragment) {

                selectNavigation(NAV_PROFILE);

            } else if (currentFragment instanceof FavoritesFragment) {

                if (guest) {

                    openFragment(new BreedListFragment());

                    selectNavigation(NAV_HOME);

                } else {

                    selectNavigation(NAV_FAVORITES);
                }

            } else {

                selectNavigation(NAV_HOME);
            }
        }
    }

    // Открываем выбранный фрагмент.
    private void openFragment(Fragment fragment) {

        FragmentManager manager =
                getSupportFragmentManager();

        // Очищаем историю предыдущего раздела.
        manager.popBackStackImmediate(
                null,
                FragmentManager.POP_BACK_STACK_INCLUSIVE
        );

        // Заменяем содержимое контейнера.
        manager.beginTransaction()
                .setReorderingAllowed(true)
                .replace(
                        R.id.fragmentContainer,
                        fragment
                )
                .commit();
    }

    // Выделяем активный раздел нижнего меню.
    private void selectNavigation(int selectedSection) {

        // Цвет активного раздела.
        int activeColor = Color.parseColor("#6750A4");

        // Цвет неактивного раздела.
        int inactiveColor = Color.parseColor("#77717F");

        // Выделяем кнопку главного экрана.
        buttonHome.setTextColor(
                selectedSection == NAV_HOME
                        ? activeColor
                        : inactiveColor
        );

        // Выделяем кнопку избранного.
        buttonFavorites.setTextColor(
                selectedSection == NAV_FAVORITES
                        ? activeColor
                        : inactiveColor
        );

        // Выделяем кнопку профиля.
        buttonProfile.setTextColor(
                selectedSection == NAV_PROFILE
                        ? activeColor
                        : inactiveColor
        );
    }
}