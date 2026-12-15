package com.example.quote_part.service;

import com.example.quote_part.dto.GroupBalanceResponseDTO;
import com.example.quote_part.dto.MemberBalanceResponseDTO;
import com.example.quote_part.exception.GroupIncompleteException;
import com.example.quote_part.model.Expense;
import com.example.quote_part.model.ExpenseGroup;
import com.example.quote_part.model.User;
import com.example.quote_part.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class BalanceService {
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private final GroupService groupService;
    private final ExpenseRepository expenseRepository;

    public BalanceService(GroupService groupService, ExpenseRepository expenseRepository) {
        this.groupService = groupService;
        this.expenseRepository = expenseRepository;
    }

    @Transactional(readOnly = true)
    public GroupBalanceResponseDTO getBalance(User currentUser, Long groupId) {
        ExpenseGroup group = groupService.findGroupForMember(currentUser, groupId);
        if(group.getTotalPercentage().compareTo(HUNDRED) !=0 ) {
            throw new GroupIncompleteException("The group must total 100% to compute the balance");
        }
        List<Expense> expenses = expenseRepository.findByGroupIdOrderByExpenseDateDesc(groupId);

        BigDecimal total = expenses.stream()
                .map(e -> e.getAmount())
                .reduce(BigDecimal.ZERO, (a,b) -> a.add(b));

        // Une ligne créée pour chaque membre
        List<MemberBalanceResponseDTO> memberBalances = group.getMembers().stream()
                .map(m -> {
                    BigDecimal paid = expenses.stream()
                            // on ne conserve que les dépenses de cet user
                            .filter(e -> e.getPaidBy().getId().equals(m.getUser().getId()))
                            .map(e -> e.getAmount())
                            .reduce(BigDecimal.ZERO, (a,b) -> a.add(b));

                    BigDecimal share = total.multiply(m.getPercentage())
                            .divide(HUNDRED, 2, RoundingMode.HALF_UP);

                    BigDecimal balance = paid.subtract(share);

                    return new MemberBalanceResponseDTO(
                            m.getUser().getId(),
                            m.getUser().getName(),
                            m.getPercentage(),
                            paid,
                            share,
                            balance);
                })
                .toList();
        return new GroupBalanceResponseDTO(group.getId(), total, memberBalances);

    }


}
