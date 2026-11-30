package ru.mirea.semina.fragmentapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

// Главная Activity содержит контейнер для фрагмента.
public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // При повороте экрана FragmentManager восстановит фрагмент сам.
        if (savedInstanceState == null) {
            Bundle arguments = new Bundle();
            arguments.putInt("my_number_student", 20);

            // Создаём фрагмент с переданными аргументами.
            getSupportFragmentManager().beginTransaction()
                    .setReorderingAllowed(true)
                    .add(R.id.fragment_container_view, BlankFragment.class, arguments)
                    .commit();
        }
    }
}
