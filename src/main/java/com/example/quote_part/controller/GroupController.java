package com.example.quote_part.controller;

import com.example.quote_part.dto.AddMemberRequestDTO;
import com.example.quote_part.dto.CreateGroupRequestDTO;
import com.example.quote_part.dto.GroupResponseDTO;
import com.example.quote_part.model.User;
import com.example.quote_part.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/groups")
public class GroupController {
    private final GroupService service;

    public GroupController(GroupService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<GroupResponseDTO> createGroup(@AuthenticationPrincipal User currentUser, @RequestBody @Valid CreateGroupRequestDTO dto) {
        GroupResponseDTO group = service.createGroup(currentUser, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(group);
    }

    @PostMapping("/{groupId}/members")
    public ResponseEntity<GroupResponseDTO> addMember(@AuthenticationPrincipal User currentUser, @PathVariable Long groupId, @RequestBody @Valid AddMemberRequestDTO dto) {
        GroupResponseDTO group = service.addMember(currentUser, groupId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(group);
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<GroupResponseDTO> getGroup(@AuthenticationPrincipal User currentUser, @PathVariable Long groupId) {
        GroupResponseDTO group = service.getGroup(currentUser, groupId);
        return ResponseEntity.ok(group);
    }

}
