package com.example.quote_part.balance.domain;

public class IncompleteGroupException extends RuntimeException {
    public IncompleteGroupException(String message) {
        super(message);
    }
}
