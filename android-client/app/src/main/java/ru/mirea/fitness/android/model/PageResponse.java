package ru.mirea.fitness.android.model;

import java.util.List;

public class PageResponse<T> {

    private List<T> content;
    private int totalPages;
    private int totalElements;
    private int number;
    private int size;
    private boolean first;
    private boolean last;
    private boolean empty;

    public List<T> getContent() {
        return content;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public int getTotalElements() {
        return totalElements;
    }

    public int getNumber() {
        return number;
    }

    public int getSize() {
        return size;
    }

    public boolean isFirst() {
        return first;
    }

    public boolean isLast() {
        return last;
    }

    public boolean isEmpty() {
        return empty;
    }
}
