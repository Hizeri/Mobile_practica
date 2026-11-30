package ru.mirea.semina.catworld;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

// Фрагмент профиля пользователя.
public class ProfileFragment extends Fragment {

    // Общая ViewModel приложения.
    private MainViewModel viewModel;

    // Подключаем XML-разметку профиля.
    public ProfileFragment() {
        super(R.layout.fragment_profile);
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

        // Находим элементы интерфейса профиля.
        TextView profileName =
                view.findViewById(R.id.profileName);

        TextView profileEmail =
                view.findViewById(R.id.profileEmail);

        TextView profileStatus =
                view.findViewById(R.id.profileStatus);

        Button logoutButton =
                view.findViewById(R.id.profileLogoutButton);

        // Получаем текущего пользователя Firebase.
        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        // Проверяем режим работы приложения.
        if (viewModel.isGuest() || user == null) {

            // Отображаем информацию для гостя.
            profileName.setText("Гость");

            profileEmail.setText("Вы не вошли в аккаунт");

            profileStatus.setText(
                    "Избранное доступно только "
                            + "авторизованным пользователям"
            );

            logoutButton.setText("Войти в аккаунт");

        } else {

            // Отображаем информацию о пользователе.
            profileName.setText("Пользователь CatWorld");

            profileEmail.setText(user.getEmail());

            profileStatus.setText(
                    "Вы авторизованы"
            );

            logoutButton.setText("Выйти из аккаунта");
        }

        // Обрабатываем нажатие кнопки выхода.
        logoutButton.setOnClickListener(v -> {

            // Завершаем текущую сессию через ViewModel.
            viewModel.logout();

            // Открываем экран авторизации.
            Intent intent = new Intent(
                    requireActivity(),
                    AuthActivity.class
            );

            // Очищаем стек Activity после выхода.
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);

            // Закрываем главный экран приложения.
            requireActivity().finish();
        });
    }
}