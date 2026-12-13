package com.example.quote_part.exception;

public class PercentageExceededException extends RuntimeException {
    public PercentageExceededException() {
        super("Total percentage of group members exceeds 100%");
    }
}
