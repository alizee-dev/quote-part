package com.example.quote_part.controller;

import com.example.quote_part.balance.domain.GroupBalance;
import com.example.quote_part.balance.port.in.ComputeBalanceUseCase;
import com.example.quote_part.dto.*;
import com.example.quote_part.model.User;
import com.example.quote_part.service.GroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Groups", description = "Groups, members and balance")
@RestController
@RequestMapping("/groups")
public class GroupController {
    private final GroupService service;
    private final ComputeBalanceUseCase computeBalanceUseCase;
//    private final BalanceService balanceService;

    public GroupController(GroupService service, ComputeBalanceUseCase computeBalanceUseCase) {
        this.service = service;
        this.computeBalanceUseCase = computeBalanceUseCase;
//        this.balanceService = balanceService;
    }

    @Operation(summary = "Create a group")
    @PostMapping
    public ResponseEntity<GroupResponseDTO> createGroup(@AuthenticationPrincipal User currentUser, @RequestBody @Valid CreateGroupRequestDTO dto) {
        GroupResponseDTO group = service.createGroup(currentUser, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(group);
    }

    @Operation(summary = "Add a member to a group")
    @PostMapping("/{groupId}/members")
    public ResponseEntity<GroupResponseDTO> addMember(@AuthenticationPrincipal User currentUser, @PathVariable Long groupId, @RequestBody @Valid AddMemberRequestDTO dto) {
        GroupResponseDTO group = service.addMember(currentUser, groupId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(group);
    }

    @Operation(summary = "Get a group with its members")
    @GetMapping("/{groupId}")
    public ResponseEntity<GroupResponseDTO> getGroup(@AuthenticationPrincipal User currentUser, @PathVariable Long groupId) {
        GroupResponseDTO group = service.getGroup(currentUser, groupId);
        return ResponseEntity.ok(group);
    }

    @Operation(summary = "Compute the group balance: who owes whom")
    @GetMapping("/{groupId}/balance")
    public ResponseEntity<GroupBalanceResponseDTO> getBalance(@AuthenticationPrincipal User currentUser, @PathVariable Long groupId) {
//        GroupBalanceResponseDTO balance = balanceService.getBalance(currentUser, groupId);
        GroupBalance balance = computeBalanceUseCase.computeBalance(currentUser.getId(), groupId);
        return ResponseEntity.ok(toResponse(balance));
    }

    // Domaine (GroupBalance) → web (GroupBalanceResponseDTO)
    private GroupBalanceResponseDTO toResponse(GroupBalance balance) {
        List<MemberBalanceResponseDTO> members = balance.members().stream()
                .map(m -> new MemberBalanceResponseDTO(
                        m.userId(),
                        m.name(),
                        m.percentage(),
                        m.paid(),
                        m.share(),
                        m.balance()))
                .toList();
        return new GroupBalanceResponseDTO(balance.groupId(), balance.totalExpenses(), members);
    }

}
