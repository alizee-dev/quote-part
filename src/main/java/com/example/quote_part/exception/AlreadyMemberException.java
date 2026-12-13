package com.example.quote_part.exception;

public class AlreadyMemberException extends RuntimeException {
    public AlreadyMemberException(Long userId, Long groupId) {
        super("User with ID " + userId + " is already a member of group with ID " + groupId);
    }
}
