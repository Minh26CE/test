package com.quiz.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import com.quiz.lib.Question;
import com.quiz.storage.Storage;

/** Ngân hàng câu hỏi: thêm, xóa, tìm kiếm và tự lưu xuống file. */
public class QuestionBank {
    private static final String PATH = "data/questions.dat";

    private final Storage storage;
    private ArrayList<Question> questions = new ArrayList<>();
    private int nextId = 1;

    public QuestionBank(Storage storage) {
        this.storage = storage;
        load();
    }

    public void add(Question q) {
        q.setId(nextId++);
        questions.add(q);
        save();
    }

    public boolean remove(int id) {
        boolean removed = questions.removeIf(q -> q.getId() == id);
        if (removed) {
            save();
        }
        return removed;
    }

    public List<Question> getAll() {
        return Collections.unmodifiableList(questions);
    }

    public List<Question> findByTopic(String topic) {
        List<Question> result = new ArrayList<>();
        for (Question q : questions) {
            if (q.getTopic().equalsIgnoreCase(topic)) {
                result.add(q);
            }
        }
        return result;
    }

    public List<Question> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Question> result = new ArrayList<>();
        for (Question q : questions) {
            if (q.getContent().toLowerCase().contains(k) || q.getTopic().toLowerCase().contains(k)) {
                result.add(q);
            }
        }
        return result;
    }

    public Set<String> getTopics() {
        Set<String> topics = new TreeSet<>();
        for (Question q : questions) {
            topics.add(q.getTopic());
        }
        return topics;
    }

    private void save() {
        try {
            storage.save(questions, PATH);
        } catch (IOException e) {
            throw new UncheckedIOException("Không lưu được dữ liệu", e);
        }
    }

    private void load() {
        if (!storage.exists(PATH)) {
            return;
        }
        try {
            ArrayList<Question> data = storage.load(PATH);
            questions = data;
            for (Question q : questions) {
                nextId = Math.max(nextId, q.getId() + 1);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Không đọc được dữ liệu: " + e.getMessage());
        }
    }
}
