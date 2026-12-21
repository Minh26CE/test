package com.quiz.lib;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Quiz implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String title;
    private final ArrayList<Question> questions;

    public Quiz(String title, List<Question> questions) {
        this.title = title;
        this.questions = new ArrayList<>(questions);
    }

    public String getTitle() { 
    	return title; 
    }
    public List<Question> getQuestions() { 
    	return Collections.unmodifiableList(questions);
    }
    public int size() { return questions.size(); }
}
