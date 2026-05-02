package com.church;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class NoteDAO {

    private final List<Note> store = new ArrayList<>();
    private int idCounter = 1;

    public List<Note> getAll() {
        return new ArrayList<>(store);
    }

    public void insert(Note n) {
        n.setId(idCounter++);
        store.add(n);
    }

    public void update(Note n) {
        for (int i = 0; i < store.size(); i++) {
            if (store.get(i).getId() == n.getId()) {
                store.set(i, n);
                return;
            }
        }
    }

    public void delete(int id) {
        store.removeIf(n -> n.getId() == id);
    }
}