package com.church;

import java.util.List;

public class noteService {

    private final NoteDAO dao = new NoteDAO();

    public List<Note> getAll() {
        return dao.getAll();
    }

    public void add(String title, String content) {
        Note n = new Note(title, content);
        dao.insert(n);
    }

    public void update(Note n, String title, String content) {
        n.setTitle(title);
        n.setContent(content);
        dao.update(n);
    }

    public void delete(Note n) {
        dao.delete(n.getId());
    }
}