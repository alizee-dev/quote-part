package com.example.quote_part.exception;

public class GroupNotFoundException extends RuntimeException {
    public GroupNotFoundException(Long groupId) {
        super("Group with ID " + groupId + " not found");
    }
}
