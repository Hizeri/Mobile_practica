package ru.mirea.semina.resultapifragmentapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

// Фрагмент ввода: отправляет одноразовый результат через FragmentManager.
public class DataFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_data, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        EditText input = view.findViewById(R.id.editTextInfo);

        // Отправка результата во вложенный BottomSheetDialogFragment.
        view.findViewById(R.id.buttonOpenBottomSheet).setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) {
                input.setError("Введите текст");
                return;
            }
            Bundle result = new Bundle();
            result.putString("key", text);
            // Дочерний FragmentManager общий для DataFragment и BottomSheet.
            getChildFragmentManager().setFragmentResult("requestKey", result);
            BottomSheetFragment bottomSheet = new BottomSheetFragment();
            bottomSheet.show(getChildFragmentManager(), "ModalBottomSheet");
        });

        // Дополнительный пример из методички: результат в Activity.
        view.findViewById(R.id.buttonSendActivity).setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) {
                input.setError("Введите текст");
                return;
            }
            Bundle result = new Bundle();
            result.putString("key", text);
            getParentFragmentManager().setFragmentResult("activity_request", result);
        });
    }
}
