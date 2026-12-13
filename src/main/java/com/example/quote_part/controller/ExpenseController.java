package com.example.quote_part.controller;

import com.example.quote_part.dto.CreateExpenseRequestDTO;
import com.example.quote_part.dto.ExpenseResponseDTO;
import com.example.quote_part.model.User;
import com.example.quote_part.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/groups/{groupId}/expenses")
public class ExpenseController {
    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<ExpenseResponseDTO> createExpense(@AuthenticationPrincipal User currentUser, @PathVariable Long groupId, @RequestBody @Valid CreateExpenseRequestDTO dto) {
        ExpenseResponseDTO expense = expenseService.createExpense(currentUser, groupId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(expense);

    }

    @GetMapping
    public ResponseEntity<List<ExpenseResponseDTO>> getExpenses(@AuthenticationPrincipal User currentUser, @PathVariable Long groupId) {
        List<ExpenseResponseDTO> list = expenseService.getExpenses(currentUser, groupId);
        return ResponseEntity.ok(list);
    }
}
