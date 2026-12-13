package com.example.quote_part.service;

import com.example.quote_part.dto.CreateExpenseRequestDTO;
import com.example.quote_part.dto.ExpenseResponseDTO;
import com.example.quote_part.model.Expense;
import com.example.quote_part.model.ExpenseGroup;
import com.example.quote_part.model.User;
import com.example.quote_part.repository.ExpenseRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final GroupService groupService; // utilisé pour la vérif findGroupForMember


    public ExpenseService(ExpenseRepository expenseRepository, GroupService groupService) {
        this.expenseRepository = expenseRepository;
        this.groupService = groupService;
    }

    // Créer une dépense
    // Vérifier le groupe et l'appartenance > créer la dépense sur base de l'expenseRequestDTO > on la sauve en base > on renvoie l'expenseResponseDTO
    @Transactional
    public ExpenseResponseDTO createExpense(User currentUser, Long groupId, CreateExpenseRequestDTO request) {
        ExpenseGroup group =  groupService.findGroupForMember(currentUser, groupId);
        Expense expense = new Expense(
                request.description(),
                request.amount(),
                request.expenseDate(),
                group,
                currentUser);
        return toResponse(expenseRepository.save(expense));
    }

    // Afficher les dépenses d'un groupe de la plus ancienne à la plus récente
    // Vérifie que le groupe existe et que l'user y appartient, récupère la liste des dépenses du groupe, map dessus pour les convertir en ExpenseResponseDTO
    @Transactional(readOnly = true)
    public List<ExpenseResponseDTO> getExpenses(User currentUser, Long groupId) {
        groupService.findGroupForMember(currentUser, groupId);
        return expenseRepository.findByGroupIdOrderByExpenseDateDesc(groupId).stream()
                .map(this::toResponse)
                .toList();
    }

    // A remplacer par MapStruct
    private ExpenseResponseDTO toResponse(Expense e) {
        return new ExpenseResponseDTO(
                e.getId(),
                e.getDescription(),
                e.getAmount(),
                e.getExpenseDate(),
                e.getCreatedAt(),
                e.getPaidBy().getId(),
                e.getPaidBy().getName()
        );
    }
}
