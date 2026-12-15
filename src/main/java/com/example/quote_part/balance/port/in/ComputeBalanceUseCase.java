package com.example.quote_part.balance.port.in;

import com.example.quote_part.balance.domain.GroupBalance;

public interface ComputeBalanceUseCase {

    // Calcule le solde d'un groupe pour l'utilisateur qui le demande
    GroupBalance computeBalance(Long userId, Long groupId);
}
