package ru.mirea.semina.fragmentmanagerapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

// Activity управляет переходами через FragmentManager.
public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .setReorderingAllowed(true)
                    .add(R.id.fragment_container_view, HeaderFragment.class, null)
                    .commit();
        }
    }

    // Вызывается после выбора элемента списка.
    public void openDetails() {
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragment_container_view, DetailsFragment.class, null)
                .addToBackStack("country_details")
                .commit();
    }
}
