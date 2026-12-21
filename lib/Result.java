package com.quiz.lib;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Kết quả một lần làm bài. */
public class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String quizTitle;
    private final int score;
    private final int total;
    private final LocalDateTime time;

    public Result(String quizTitle, int score, int total) {
        this.quizTitle = quizTitle;
        this.score = score;
        this.total = total;
        this.time = LocalDateTime.now();
    }

    public String getQuizTitle() { 
    	return quizTitle; 
    }
    public int getScore() {
    	return score; 
    }
    public int getTotal() { 
    	return total; 
    }

    public double getPercent() {
        return total == 0 ? 0 : score * 100.0 / total;
    }

    public String getTimeText() {
        return time.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
