package com.example.dao;

import java.util.List;

public class GenericDAO<T> {

    private final List<T> items;

    public GenericDAO(List<T> items) {
        this.items = items;
    }

    public List<T> getAll() {
        return items;
    }

    public void add(T item) {
        items.add(item);
    }

    public void update(T updatedItem) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).equals(updatedItem)) {
                items.set(i, updatedItem);
                return;
            }
        }
    }

    public void delete(T item) {
        items.remove(item);
    }
}