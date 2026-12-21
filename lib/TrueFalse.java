package com.quiz.lib;

public class TrueFalse extends Question {
    private static final long serialVersionUID = 1L;

    private final boolean correct;

    public TrueFalse(String content, String topic, String difficulty, boolean correct) {
        super(content, topic, difficulty);
        this.correct = correct;
    }

    @Override
    public String getType() { 
        return "Đúng/Sai"; 
    }

    @Override
    public String[] getChoices() { 
        return new String[] { "Đúng", "Sai" }; 
    }

    @Override
    public int getCorrectIndex() { 
        return correct ? 0 : 1; 
    }
}
