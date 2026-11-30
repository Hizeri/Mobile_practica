package ru.mirea.semina.fragmentapp;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;
import java.util.List;

// Фрагмент показывает список дел и номер студента из Bundle.
public class BlankFragment extends Fragment {
    private final List<TodoItem> todos = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        Log.d("BlankFragment", "onCreateView");
        return inflater.inflate(R.layout.fragment_blank, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Читаем номер из аргументов, переданных Activity.
        int numberStudent = requireArguments().getInt("my_number_student", 0);
        Log.d("BlankFragment", "Номер студента: " + numberStudent);
        TextView number = view.findViewById(R.id.studentNumber);
        number.setText("Номер по списку: " + numberStudent);

        // Учебный локальный список: сервер для задания №6 не требуется.
        if (todos.isEmpty()) {
            todos.add(new TodoItem("Покушать", true));
            todos.add(new TodoItem("Покормить кошку", true));
            todos.add(new TodoItem("Поспать", true));
            todos.add(new TodoItem("Прогенералить", false));
            todos.add(new TodoItem("Пострить белье", false));
            todos.add(new TodoItem("Сходить в магазин", false));
        }
        TextView summary = view.findViewById(R.id.todoSummary);
        ListView listView = view.findViewById(R.id.todoList);
        TodoAdapter adapter = new TodoAdapter(requireContext(), todos, () -> updateSummary(summary));
        listView.setAdapter(adapter);
        updateSummary(summary);
    }

    private void updateSummary(TextView summary) {
        int done = 0;
        for (TodoItem item : todos) {
            if (item.isCompleted()) done++;
        }
        summary.setText("Выполнено: " + done + " из " + todos.size());
    }
}
