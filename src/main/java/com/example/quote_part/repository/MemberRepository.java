package com.example.quote_part.repository;

import com.example.quote_part.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // Vérifier si un membre existe déjà dans un groupe donné
    boolean existsByUserIdAndGroupId(Long userId, Long groupId);
}
