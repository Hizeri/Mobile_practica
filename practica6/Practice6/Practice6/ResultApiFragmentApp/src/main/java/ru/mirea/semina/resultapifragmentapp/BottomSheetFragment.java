package ru.mirea.semina.resultapifragmentapp;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

// Диалог снизу получает результат от DataFragment без прямой ссылки на него.
public class BottomSheetFragment extends BottomSheetDialogFragment {
    private String receivedText = "";

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Listener активируется, когда фрагмент достигнет STARTED.
        getParentFragmentManager().setFragmentResultListener(
                "requestKey", this, (requestKey, bundle) -> {
                    receivedText = bundle.getString("key", "");
                    Log.d("BottomSheetFragment", "Получено: " + receivedText);
                    if (getView() != null) {
                        TextView text = getView().findViewById(R.id.bottomSheetResult);
                        text.setText(receivedText);
                    }
                });
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bottom_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ((TextView) view.findViewById(R.id.bottomSheetResult)).setText(receivedText);
        view.findViewById(R.id.buttonCloseSheet).setOnClickListener(v -> dismiss());
    }
}
