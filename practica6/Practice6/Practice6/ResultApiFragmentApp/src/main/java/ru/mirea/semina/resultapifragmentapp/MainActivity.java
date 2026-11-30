package ru.mirea.semina.resultapifragmentapp;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

// Activity показывает DataFragment и принимает отдельный Fragment Result.
public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        TextView activityResult = findViewById(R.id.activityResult);

        // Слушатель результата для Activity.
        getSupportFragmentManager().setFragmentResultListener(
                "activity_request", this, (requestKey, bundle) -> {
                    String result = bundle.getString("key", "");
                    activityResult.setText("Activity получила: " + result);
                });

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .setReorderingAllowed(true)
                    .add(R.id.fragment_container_view, DataFragment.class, null)
                    .commit();
        }
    }
}
