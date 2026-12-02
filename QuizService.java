package com.quiz.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.quiz.exception.InvalidQuestionException;
import com.quiz.lib.Question;
import com.quiz.lib.Quiz;
import com.quiz.lib.Result;
import com.quiz.storage.Storage;

public class QuizService {
    public static final String ALL_TOPICS = "Tất cả";
    private static final String RESULT_PATH = "data/results.dat";

    private final QuestionBank bank;
    private final Storage storage;
    private ArrayList<Result> history = new ArrayList<>();

    public QuizService(QuestionBank bank, Storage storage) {
        this.bank = bank;
        this.storage = storage;
        loadHistory();
    }

    /** Tạo bài quiz ngẫu nhiên theo chủ đề và số câu. */
    public Quiz createQuiz(String topic, int count) {
        List<Question> pool = (topic == null || topic.equals(ALL_TOPICS))
                ? new ArrayList<>(bank.getAll())
                : bank.findByTopic(topic);
        if (pool.isEmpty()) {
            throw new InvalidQuestionException("Chưa có câu hỏi nào cho chủ đề này");
        }
        Collections.shuffle(pool);
        int n = Math.min(count, pool.size());
        return new Quiz("Quiz " + (topic == null ? ALL_TOPICS : topic), pool.subList(0, n));
    }

    public void saveResult(Result r) {
        history.add(r);
        try {
            storage.save(history, RESULT_PATH);
        } catch (IOException e) {
            throw new UncheckedIOException("Không lưu được kết quả", e);
        }
    }

    public List<Result> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /** Điểm trung bình theo phần trăm (0-100). */
    public double getAveragePercent() {
        if (history.isEmpty()) {
            return 0;
        }
        double sum = 0;
        for (Result r : history) {
            sum += r.getPercent();
        }
        return sum / history.size();
    }

    private void loadHistory() {
        if (!storage.exists(RESULT_PATH)) {
            return;
        }
        try {
            ArrayList<Result> data = storage.load(RESULT_PATH);
            history = data;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Không đọc được lịch sử: " + e.getMessage());
        }
    }
}
