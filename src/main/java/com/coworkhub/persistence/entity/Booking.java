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
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reserva de una sala a nombre de un miembro. */
@Entity
@Table(name = "bookings", indexes = {
        @Index(name = "idx_bookings_room_time", columnList = "room_id, start_time, end_time"),
        @Index(name = "idx_bookings_member_time", columnList = "member_id, start_time")
})
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "attendees", nullable = false)
    private int attendees;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(name = "room_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal roomCost = BigDecimal.ZERO;

    @Column(name = "services_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal servicesCost = BigDecimal.ZERO;

    @Column(name = "total_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCost = BigDecimal.ZERO;

    @Column(name = "cancellation_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal cancellationFee = BigDecimal.ZERO;

    /** Los detalles viven y mueren con la reserva: cascade ALL + orphanRemoval. */
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BookingItem> items = new ArrayList<>();

    protected Booking() {
    }

    public Booking(Room room, Member member, LocalDateTime startTime, LocalDateTime endTime, int attendees) {
        this.room = room;
        this.member = member;
        this.startTime = startTime;
        this.endTime = endTime;
        this.attendees = attendees;
        this.status = BookingStatus.PENDING;
    }

    // ---------- Comportamiento ----------

    public long durationMinutes() {
        return Duration.between(startTime, endTime).toMinutes();
    }

    public Optional<BookingItem> findItem(Long serviceId) {
        return items.stream()
                .filter(item -> item.getService().getId().equals(serviceId))
                .findFirst();
    }

    /** Agrega un servicio; si ya estaba, suma la cantidad. */
    public void addService(AdditionalService service, int quantity) {
        findItem(service.getId()).ifPresentOrElse(
                item -> item.addQuantity(quantity),
                () -> {
                    BookingItem item = new BookingItem(service, quantity);
                    item.setBooking(this);
                    items.add(item);
                });
        recalculateTotals();
    }

    public void removeItem(BookingItem item) {
        items.remove(item);
        item.setBooking(null);
        recalculateTotals();
    }

    public void assignRoomCost(BigDecimal roomCost) {
        this.roomCost = roomCost;
        recalculateTotals();
    }

    /** servicesCost = Σ quantity × appliedUnitPrice; totalCost = roomCost + servicesCost. */
    public void recalculateTotals() {
        this.servicesCost = items.stream()
                .map(BookingItem::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalCost = roomCost.add(servicesCost);
    }

    public void changeStatus(BookingStatus newStatus) {
        this.status = newStatus;
    }

    public void cancel(BigDecimal fee) {
        this.status = BookingStatus.CANCELLED;
        this.cancellationFee = fee;
    }

    // ---------- Getters ----------

    public Long getId() { return id; }

    public Room getRoom() { return room; }

    public Member getMember() { return member; }

    public LocalDateTime getStartTime() { return startTime; }

    public LocalDateTime getEndTime() { return endTime; }

    public int getAttendees() { return attendees; }

    public BookingStatus getStatus() { return status; }

    public BigDecimal getRoomCost() { return roomCost; }

    public BigDecimal getServicesCost() { return servicesCost; }

    public BigDecimal getTotalCost() { return totalCost; }

    public BigDecimal getCancellationFee() { return cancellationFee; }

    public List<BookingItem> getItems() { return items; }
}
