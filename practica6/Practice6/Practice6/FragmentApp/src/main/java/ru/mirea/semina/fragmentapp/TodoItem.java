package ru.mirea.semina.fragmentapp;

// Простая модель дела и его состояния.
public class TodoItem {
    private final String title;
    private boolean completed;

    public TodoItem(String title, boolean completed) {
        this.title = title;
        this.completed = completed;
    }
    public String getTitle() { return title; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
