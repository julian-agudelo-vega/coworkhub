package com.coworkhub.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Miembro: cliente del coworking que contrata un plan.
 * Está unido 1 a 1 con su cuenta (UserAccount). La cuenta es opcional: un miembro sin cuenta
 * no inicia sesión y el personal reserva a su nombre.
 * RN-11: documento y email únicos.
 */
@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "document_number", nullable = false, unique = true, length = 20)
    private String documentNumber;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MemberStatus status = MemberStatus.ACTIVE;

    /** Lado dueño de la relación N → 1 con el plan. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private MembershipPlan plan;

    /**
     * Lado dueño del 1 ↔ 1 con la cuenta. Con cascade ALL, guardar el miembro guarda su cuenta
     * y borrar el miembro borra su cuenta (orphanRemoval).
     */
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_account_id", unique = true)
    private UserAccount userAccount;

    protected Member() {
    }

    public Member(String documentNumber, String fullName, String email, MembershipPlan plan, UserAccount userAccount) {
        this.documentNumber = documentNumber;
        this.fullName = fullName;
        this.email = email;
        this.plan = plan;
        this.userAccount = userAccount;
        this.status = MemberStatus.ACTIVE;
    }

    public boolean isActive() {
        return status == MemberStatus.ACTIVE;
    }

    public Long getId() { return id; }

    public String getDocumentNumber() { return documentNumber; }

    public String getFullName() { return fullName; }

    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }

    public MemberStatus getStatus() { return status; }

    public void setStatus(MemberStatus status) { this.status = status; }

    public MembershipPlan getPlan() { return plan; }

    public void setPlan(MembershipPlan plan) { this.plan = plan; }

    public UserAccount getUserAccount() { return userAccount; }
}
