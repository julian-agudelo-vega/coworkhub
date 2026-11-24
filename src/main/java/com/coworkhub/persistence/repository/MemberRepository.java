package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    /** Listado con filtros opcionales, sin N+1 (plan y cuenta en la misma consulta). */
    @EntityGraph(attributePaths = {"plan", "userAccount"})
    @Query("""
            select m from Member m
            where (:name is null or lower(m.fullName) like lower(concat('%', :name, '%')))
              and (:status is null or m.status = :status)
            order by m.id
            """)
    List<Member> search(@Param("name") String name, @Param("status") MemberStatus status);

    @EntityGraph(attributePaths = {"plan", "userAccount"})
    Optional<Member> findWithDetailsById(Long id);

    Optional<Member> findByUserAccount_Username(String username);

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPlan_Id(Long planId);
}
