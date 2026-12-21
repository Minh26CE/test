package com.quiz.lib;

import com.quiz.exception.ExceptionReturn;

public class MultiChoice extends Question {
    private static final long serialVersionUID = 1L;

    private final String[] options;
    private final int correctIndex;

    public MultiChoice(String content, String topic, String difficulty, String[] options, int check) {
        super(content, topic, difficulty);
        if (options == null || options.length < 2) {
            throw new ExceptionReturn("Phải có ít nhất 2 đáp án");
        }
        for (String o : options) {
            if (o == null || o.trim().isEmpty()) {
                throw new ExceptionReturn("Đáp án không được để trống");
            }
        }
        if (check < 0 || check >= options.length) {
            throw new ExceptionReturn("Đáp án đúng không hợp lệ");
        }
        this.options = options.clone();
        this.correctIndex = check;
    }

    @Override
    public String getType() { 
    	return "Trắc nghiệm"; 
    }

    @Override
    public String[] getChoices() {
    	return options.clone(); 
    }

    @Override
    public int getCorrectIndex() { 
    	return correctIndex; 
    }
}
