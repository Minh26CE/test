package com.quiz.exception;

public class ExceptionReturn extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ExceptionReturn(String message) {
        super(message);
    }
}
