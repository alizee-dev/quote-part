package com.example.quote_part.balance.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

// Coeur de l'hexagone : calcul du solde
public class BalanceCalculator {
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public GroupBalance calculate(Long groupId, List<MemberShare> members, List<ExpenseLine> expenses) {
        // 1. Vérifie que le total des pourcentages = 100 %, sinon exception
        BigDecimal totalPercentage = members.stream()
                .map(m -> m.percentage())
                .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));
        if (totalPercentage.compareTo(HUNDRED) != 0) {
            throw new IncompleteGroupException("The group must total 100% to compute the balance");
        }

        // 2. Calcul du total dépenses du groupe
        BigDecimal total = expenses.stream()
                .map(e -> e.amount())
                .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));

        // 3. Création de la liste des dépenses : 1 ligne/membre (payé, part, solde)
        List<MemberBalance> balances = members.stream()
                .map(m -> {
                    BigDecimal paid = expenses.stream()
                            .filter(e -> e.payerId().equals(m.userId()))
                            .map(e -> e.amount())
                            .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));

                    BigDecimal share = total.multiply(m.percentage())
                            .divide(HUNDRED, 2, RoundingMode.HALF_UP);

                    BigDecimal balance = paid.subtract(share);

                    return new MemberBalance(m.userId(), m.name(), m.percentage(), paid, share, balance);
                })
                .toList();

        return new GroupBalance(groupId, total, balances);

    }
}

