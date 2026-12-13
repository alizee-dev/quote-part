package com.example.quote_part.exception;

public class NotGroupMemberException extends RuntimeException {
    public NotGroupMemberException(Long userId, Long groupId) {
        super("User with ID " + userId + " is not a member of group with ID " + groupId);
    }
}
