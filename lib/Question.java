package com.quiz.lib;

import java.io.Serializable;
import com.quiz.exception.ExceptionReturn;

public abstract class Question implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private final String content;
    private final String topic;
    private final String difficulty;

    protected Question(String content, String topic, String difficulty) {
        if (content == null || content.trim().isEmpty()) {
            throw new ExceptionReturn("Nội dung câu hỏi không được để trống");
        }
        if (topic == null || topic.trim().isEmpty()) {
            throw new ExceptionReturn("Chủ đề không được để trống");
        }
        this.content = content.trim();
        this.topic = topic.trim();
        this.difficulty = difficulty;
    }

    public int getId() { 
    	return id; 
    }
    public void setId(int id) { 
    	this.id = id; 
    }
    public String getContent() { 
    	return content; 
    }
    public String getTopic() { 
    	return topic; 
    }
    public String getDifficulty() { 
    	return difficulty; 
    }

    public abstract String getType();
    public abstract String[] getChoices();
    public abstract int getCorrectIndex();

    public boolean checkAnswer(int choiceIndex) {
        return choiceIndex == getCorrectIndex();
    }
}
