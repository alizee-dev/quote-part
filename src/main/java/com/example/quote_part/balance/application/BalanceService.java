package com.example.quote_part.balance.application;

import com.example.quote_part.balance.domain.BalanceCalculator;
import com.example.quote_part.balance.domain.ExpenseLine;
import com.example.quote_part.balance.domain.GroupBalance;
import com.example.quote_part.balance.domain.MemberShare;
import com.example.quote_part.balance.port.in.ComputeBalanceUseCase;
import com.example.quote_part.balance.port.out.LoadBalanceDataPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BalanceService implements ComputeBalanceUseCase {
    private final LoadBalanceDataPort loadBalanceDataPort;
    // Le domaine n'a pas d'annotation : non créé par Spring
    private final BalanceCalculator calculator = new BalanceCalculator();

    public BalanceService(LoadBalanceDataPort loadBalanceDataPort) {
        this.loadBalanceDataPort = loadBalanceDataPort;
    }

    @Override
    @Transactional(readOnly = true)
    public GroupBalance computeBalance(Long userId, Long groupId) {

        // Demander à l'extérieur : accès, membres, dépenses
        loadBalanceDataPort.checkAccess(userId, groupId);
        List<MemberShare> members = loadBalanceDataPort.loadMembers(groupId);
        List<ExpenseLine> expenses = loadBalanceDataPort.loadExpenses(groupId);

        // Donner tout au domaine, qui calcule
        return calculator.calculate(groupId, members, expenses);
    }
}
