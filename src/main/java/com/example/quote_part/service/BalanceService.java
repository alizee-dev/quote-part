//package com.example.quote_part.service;
//
//import com.example.quote_part.dto.GroupBalanceResponseDTO;
//import com.example.quote_part.dto.MemberBalanceResponseDTO;
//import com.example.quote_part.exception.GroupIncompleteException;
//import com.example.quote_part.model.Expense;
//import com.example.quote_part.model.ExpenseGroup;
//import com.example.quote_part.model.User;
//import com.example.quote_part.repository.ExpenseRepository;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.util.List;
//
//@Service
//public class BalanceService {
//    private static final BigDecimal HUNDRED = new BigDecimal("100");
//    private final GroupService groupService;
//    private final ExpenseRepository expenseRepository;
//
//    public BalanceService(GroupService groupService, ExpenseRepository expenseRepository) {
//        this.groupService = groupService;
//        this.expenseRepository = expenseRepository;
//    }
//
//    @Transactional(readOnly = true)
//    public GroupBalanceResponseDTO getBalance(User currentUser, Long groupId) {
//
//        // 1. Récupérer le groupe si l'user peut y accéder ou lever une exception
//        // HEXA : extérieur - adaptateur
//        ExpenseGroup group = groupService.findGroupForMember(currentUser, groupId);
//
//        // 2. Vérifier que le groupe comptabilise les 100% ou lever une exception
//        // HEXA : coeur - BalanceCalculator
//        if(group.getTotalPercentage().compareTo(HUNDRED) !=0 ) {
//            throw new GroupIncompleteException("The group must total 100% to compute the balance");
//        }
//
//        // 3. Récupérer les dépenses du groupe en base
//        // HEXA : extérieur - adaptateur
//        List<Expense> expenses = expenseRepository.findByGroupIdOrderByExpenseDateDesc(groupId);
//
//        // 4. Calculer le total des dépenses
//        // HEXA : coeur - BalanceCalculator
//        BigDecimal total = expenses.stream()
//                .map(e -> e.getAmount())
//                .reduce(BigDecimal.ZERO, (a,b) -> a.add(b));
//
//        // 5. Créer une ligne dans le tableau pour chaque membre
//        // HEXA : coeur - BalanceCalculator
//        List<MemberBalanceResponseDTO> memberBalances = group.getMembers().stream()
//                .map(m -> {
//
//                    // Ce que le membre a payé
//                    BigDecimal paid = expenses.stream()
//                            // on ne conserve que les dépenses de cet user
//                            .filter(e -> e.getPaidBy().getId().equals(m.getUser().getId()))
//                            .map(e -> e.getAmount())
//                            .reduce(BigDecimal.ZERO, (a,b) -> a.add(b));
//
//                    // Sa part
//                    BigDecimal share = total.multiply(m.getPercentage())
//                            .divide(HUNDRED, 2, RoundingMode.HALF_UP);
//
//                    // Son solde
//                    BigDecimal balance = paid.subtract(share);
//
//                    // Créer la ligne
//                    return new MemberBalanceResponseDTO(
//                            m.getUser().getId(),
//                            m.getUser().getName(),
//                            m.getPercentage(),
//                            paid,
//                            share,
//                            balance);
//                })
//                .toList();
//
//        // 6. Renvoyer le tableau entier (groupe, total, lignes)
//        return new GroupBalanceResponseDTO(group.getId(), total, memberBalances);
//    }
//
//
//}
