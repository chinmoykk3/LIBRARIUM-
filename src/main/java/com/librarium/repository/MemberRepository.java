package com.librarium.repository;

import com.librarium.model.Member;
import com.librarium.model.MembershipType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {

    List<Member> findAllByOrderByIdDesc();

    List<Member> findTop5ByOrderByIdDesc();

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("""
            SELECT m FROM Member m
            WHERE (:query IS NULL OR :query = ''
                   OR LOWER(m.fullName) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(m.email) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(COALESCE(m.phone, '')) LIKE LOWER(CONCAT('%', :query, '%')))
              AND (:membershipType IS NULL OR m.membershipType = :membershipType)
            ORDER BY m.id DESC
            """)
    List<Member> searchMembers(@Param("query") String query, @Param("membershipType") MembershipType membershipType);
}
