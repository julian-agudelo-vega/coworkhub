package com.coworkhub.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

/**
 * Detalle de una reserva: un servicio adicional con su cantidad.
 * appliedUnitPrice guarda el precio vigente al agregarlo (RN-07), aunque después cambie el precio del servicio.
 */
@Entity
@Table(name = "booking_items",
        uniqueConstraints = @UniqueConstraint(name = "uk_booking_items_booking_service",
                columnNames = {"booking_id", "additional_service_id"}))
public class BookingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Lado dueño de la relación con la reserva. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "additional_service_id", nullable = false)
    private AdditionalService service;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "applied_unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal appliedUnitPrice;

    protected BookingItem() {
    }

    public BookingItem(AdditionalService service, int quantity) {
        this.service = service;
        this.quantity = quantity;
        this.appliedUnitPrice = service.getUnitPrice();
    }

    public BigDecimal subtotal() {
        return appliedUnitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public void addQuantity(int extra) {
        this.quantity += extra;
    }

    public Long getId() { return id; }

    public Booking getBooking() { return booking; }

    void setBooking(Booking booking) { this.booking = booking; }

    public AdditionalService getService() { return service; }

    public int getQuantity() { return quantity; }

    public BigDecimal getAppliedUnitPrice() { return appliedUnitPrice; }
}
