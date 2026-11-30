package ru.mirea.semina.fragmentapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import java.util.List;

// Адаптер отображает заголовок дела и его состояние через CheckBox.
public class TodoAdapter extends BaseAdapter {
    private final LayoutInflater inflater;
    private final List<TodoItem> items;
    private final Runnable onChanged;

    public TodoAdapter(Context context, List<TodoItem> items, Runnable onChanged) {
        inflater = LayoutInflater.from(context);
        this.items = items;
        this.onChanged = onChanged;
    }
    @Override public int getCount() { return items.size(); }
    @Override public TodoItem getItem(int position) { return items.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView != null ? convertView :
                inflater.inflate(R.layout.item_todo, parent, false);
        CheckBox checkBox = row.findViewById(R.id.todoCheckBox);
        TodoItem item = getItem(position);
        // Сбрасываем слушатель при повторном использовании строки.
        checkBox.setOnCheckedChangeListener(null);
        checkBox.setText(item.getTitle());
        checkBox.setChecked(item.isCompleted());
        checkBox.setOnCheckedChangeListener((button, checked) -> {
            item.setCompleted(checked);
            onChanged.run();
        });
        return row;
    }
}
