package com.example.quote_part.balance.port.out;

import com.example.quote_part.balance.domain.ExpenseLine;
import com.example.quote_part.balance.domain.MemberShare;

import java.util.List;

public interface LoadBalanceDataPort {
    // Vérifie si le groupe existe et si l'utilisateur peut le consulter, sinon lance une exception
    void checkAccess(Long userId, Long groupId);

    // Récupère les membres du groupe avec leur pourcentage
    List<MemberShare> loadMembers(Long groupId);

    // Récupère les dépenses du groupe (qui a payé combien)
    List<ExpenseLine> loadExpenses(Long groupId);
}
