package com.example.quote_part.repository;

import com.example.quote_part.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    //Affichage des dépenses d'un groupe
    List<Expense> findByGroupIdOrderByExpenseDateDesc(Long groupId);
}
