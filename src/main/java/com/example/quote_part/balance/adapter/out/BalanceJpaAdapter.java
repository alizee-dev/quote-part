package com.example.quote_part.balance.adapter.out;

import com.example.quote_part.balance.domain.ExpenseLine;
import com.example.quote_part.balance.domain.MemberShare;
import com.example.quote_part.balance.port.out.LoadBalanceDataPort;
import com.example.quote_part.exception.GroupNotFoundException;
import com.example.quote_part.exception.NotGroupMemberException;
import com.example.quote_part.repository.ExpenseGroupRepository;
import com.example.quote_part.repository.ExpenseRepository;
import com.example.quote_part.repository.MemberRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BalanceJpaAdapter implements LoadBalanceDataPort {

    private final ExpenseGroupRepository groupRepository;
    private final MemberRepository memberRepository;
    private final ExpenseRepository expenseRepository;

    public BalanceJpaAdapter(ExpenseGroupRepository groupRepository,
                             MemberRepository memberRepository,
                             ExpenseRepository expenseRepository) {
        this.groupRepository = groupRepository;
        this.memberRepository = memberRepository;
        this.expenseRepository = expenseRepository;
    }

    // Le groupe existe ? L'utilisateur en est membre ?
    @Override
    public void checkAccess(Long userId, Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new GroupNotFoundException(groupId);
        }
        if (!memberRepository.existsByUserIdAndGroupId(userId, groupId)) {
            throw new NotGroupMemberException(userId, groupId);
        }
    }

    // Entités Member (JPA) → MemberShare (domaine)
    @Override
    public List<MemberShare> loadMembers(Long groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new GroupNotFoundException(groupId))
                .getMembers().stream()
                .map(m -> new MemberShare(
                        m.getUser().getId(),
                        m.getUser().getName(),
                        m.getPercentage()))
                .toList();
    }

    // Entités Expense (JPA) → ExpenseLine (domaine)
    @Override
    public List<ExpenseLine> loadExpenses(Long groupId) {
        return expenseRepository.findByGroupIdOrderByExpenseDateDesc(groupId).stream()
                .map(e -> new ExpenseLine(
                        e.getPaidBy().getId(),
                        e.getAmount()))
                .toList();
    }
}