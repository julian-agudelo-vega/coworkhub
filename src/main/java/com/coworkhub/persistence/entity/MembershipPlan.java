package com.coworkhub.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Plan de membresía. RN-11: nombre único. */
@Entity
@Table(name = "membership_plans")
public class MembershipPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 80)
    private String name;

    /** Horas que el plan incluye cada mes y que no se cobran (RN-07). */
    @Column(name = "included_hours_per_month", nullable = false)
    private int includedHoursPerMonth;

    /** Descuento en porcentaje (0-100) sobre la tarifa de las horas excedentes (RN-07). */
    @Column(name = "overage_discount", nullable = false, precision = 5, scale = 2)
    private BigDecimal overageDiscount;

    /** Máximo de reservas activas futuras (RN-06). */
    @Column(name = "max_active_bookings", nullable = false)
    private int maxActiveBookings;

    @OneToMany(mappedBy = "plan", fetch = FetchType.LAZY)
    private List<Member> members = new ArrayList<>();

    protected MembershipPlan() {
    }

    public MembershipPlan(String name, int includedHoursPerMonth, BigDecimal overageDiscount, int maxActiveBookings) {
        this.name = name;
        this.includedHoursPerMonth = includedHoursPerMonth;
        this.overageDiscount = overageDiscount;
        this.maxActiveBookings = maxActiveBookings;
    }

    public Long getId() { return id; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public int getIncludedHoursPerMonth() { return includedHoursPerMonth; }

    public void setIncludedHoursPerMonth(int includedHoursPerMonth) { this.includedHoursPerMonth = includedHoursPerMonth; }

    public BigDecimal getOverageDiscount() { return overageDiscount; }

    public void setOverageDiscount(BigDecimal overageDiscount) { this.overageDiscount = overageDiscount; }

    public int getMaxActiveBookings() { return maxActiveBookings; }

    public void setMaxActiveBookings(int maxActiveBookings) { this.maxActiveBookings = maxActiveBookings; }

    public List<Member> getMembers() { return members; }
}
