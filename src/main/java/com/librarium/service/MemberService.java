package com.librarium.service;

import com.librarium.model.ActivityType;
import com.librarium.model.BorrowingStatus;
import com.librarium.model.Member;
import com.librarium.model.MembershipType;
import com.librarium.repository.BorrowingRepository;
import com.librarium.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final BorrowingRepository borrowingRepository;
    private final ActivityService activityService;

    public MemberService(
            MemberRepository memberRepository,
            BorrowingRepository borrowingRepository,
            ActivityService activityService) {
        this.memberRepository = memberRepository;
        this.borrowingRepository = borrowingRepository;
        this.activityService = activityService;
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAllByOrderByIdDesc();
    }

    public List<Member> searchMembers(String query, MembershipType membershipType) {
        return memberRepository.searchMembers(
                query != null ? query.trim() : null,
                membershipType
        );
    }

    public Member getMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found with ID: " + id));
    }

    @Transactional
    public Member createMember(Member form) {
        if (memberRepository.existsByEmailIgnoreCase(form.getEmail().trim())) {
            throw new IllegalArgumentException("A member with email '" + form.getEmail() + "' already exists.");
        }
        Member member = new Member();
        applyMemberFields(member, form);
        Member saved = memberRepository.save(member);
        activityService.log("New Member", saved.getFullName() + " joined the library.", ActivityType.MEMBER);
        return saved;
    }

    @Transactional
    public Member updateMember(Long id, Member form) {
        Member existing = getMemberById(id);
        if (memberRepository.existsByEmailIgnoreCaseAndIdNot(form.getEmail().trim(), id)) {
            throw new IllegalArgumentException("Another member already uses email '" + form.getEmail() + "'.");
        }
        applyMemberFields(existing, form);
        Member saved = memberRepository.save(existing);
        activityService.log("Member Updated", saved.getFullName() + "'s profile was updated.", ActivityType.MEMBER);
        return saved;
    }

    @Transactional
    public void deleteMember(Long id) {
        Member member = getMemberById(id);
        if (borrowingRepository.countByMemberIdAndStatusNot(id, BorrowingStatus.RETURNED) > 0) {
            throw new IllegalStateException("Cannot delete " + member.getFullName() + " while they have active borrowed books.");
        }
        if (borrowingRepository.countByMemberId(id) > 0) {
            throw new IllegalStateException("Cannot delete " + member.getFullName() + " because they have borrowing history. Deactivate them instead.");
        }
        memberRepository.delete(member);
        activityService.log("Member Deleted", member.getFullName() + " was removed from the library.", ActivityType.MEMBER);
    }

    private void applyMemberFields(Member target, Member source) {
        target.setFullName(source.getFullName().trim());
        target.setEmail(source.getEmail().trim());
        target.setPhone(source.getPhone() != null ? source.getPhone().trim() : null);
        target.setAddress(source.getAddress() != null ? source.getAddress().trim() : null);
        target.setMembershipType(source.getMembershipType() != null ? source.getMembershipType() : MembershipType.STANDARD);
        target.setJoinDate(source.getJoinDate() != null ? source.getJoinDate() : LocalDate.now());
        target.setActive(source.isActive());
    }
}
