package com.example.quote_part.service;

import com.example.quote_part.dto.AddMemberRequestDTO;
import com.example.quote_part.dto.CreateGroupRequestDTO;
import com.example.quote_part.dto.GroupResponseDTO;
import com.example.quote_part.dto.MemberResponseDTO;
import com.example.quote_part.exception.*;
import com.example.quote_part.model.ExpenseGroup;
import com.example.quote_part.model.Member;
import com.example.quote_part.model.User;
import com.example.quote_part.repository.ExpenseGroupRepository;
import com.example.quote_part.repository.MemberRepository;
import com.example.quote_part.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GroupService {
    private static final BigDecimal HUNDRED = new BigDecimal("100.00");

    private final ExpenseGroupRepository expenseGroupRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;

    public GroupService(ExpenseGroupRepository expenseGroupRepository, MemberRepository memberRepository, UserRepository userRepository) {
        this.expenseGroupRepository = expenseGroupRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public GroupResponseDTO createGroup(User currentUser, CreateGroupRequestDTO request) {
        ExpenseGroup group = new ExpenseGroup(request.name());
        Member creator = new Member(currentUser, group, request.percentage());
        group.addMember(creator);
        ExpenseGroup saved = expenseGroupRepository.save(group);
        return toResponse(saved);
    }

    @Transactional
    // Récupère le groupe s'il existe et si le currentUser en est membre, vérifier si le user existe, vérifie s'il est déja membre du groupe,
    // vérifie si le total des pourcentages est inférieur à 100,
    // ajoute le membre
    public GroupResponseDTO addMember(User currentUser, Long groupId, AddMemberRequestDTO request) {
        ExpenseGroup group = findGroupForMember(currentUser, groupId);
        User userToAdd = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UserNotFoundException("No user with this email"));
        if(memberRepository.existsByUserIdAndGroupId(userToAdd.getId(), groupId)) {
            throw new AlreadyMemberException(userToAdd.getId(), groupId);
        }

        BigDecimal newTotal = group.getTotalPercentage().add(request.percentage());
        if(newTotal.compareTo(HUNDRED) > 0) {
            throw new PercentageExceededException();
        }

        group.addMember(new Member(userToAdd, group, request.percentage() ));
        return toResponse(expenseGroupRepository.save(group));
    }

    @Transactional(readOnly = true)
    public GroupResponseDTO getGroup(User currentUser, Long groupId) {
        return toResponse(findGroupForMember(currentUser, groupId));
    }

    // A remplacer par mapStruct
    private GroupResponseDTO toResponse(ExpenseGroup group) {
        List<MemberResponseDTO> members = group.getMembers().stream()
                .map(m -> new MemberResponseDTO(
                        m.getId(),
                        m.getUser().getId(),
                        m.getUser().getName(),
                        m.getUser().getEmail(),
                        m.getPercentage()))
                .toList();

        return new GroupResponseDTO(
                group.getId(),
                group.getName(),
                group.getCreatedAt(),
                group.getTotalPercentage(),
                members);
    }

    // Vérifie si le groupe existe et si l'utilisateur actuel est membre du groupe. Si le groupe n'existe pas,
    // une exception GroupNotFoundException est levée.
    // public car réutilisée dans ExpenseService
    public ExpenseGroup findGroupForMember(User currentUser, Long groupId) {
        ExpenseGroup group = expenseGroupRepository.findById(groupId)
                .orElseThrow(() -> new GroupNotFoundException(groupId));
        if(!memberRepository.existsByUserIdAndGroupId(currentUser.getId(), groupId)) {
            throw new NotGroupMemberException(currentUser.getId(), groupId);
        }
        return group;
    }

}
