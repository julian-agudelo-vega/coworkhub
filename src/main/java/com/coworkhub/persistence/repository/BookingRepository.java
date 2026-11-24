package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * RN-01: ¿hay una reserva activa de la sala que se cruce con [start, end)?
     * Desigualdades estrictas: si una termina justo cuando empieza la otra, no se cruzan.
     */
    @Query("""
            select count(b) > 0 from Booking b
            where b.room.id = :roomId
              and b.status in :statuses
              and b.startTime < :end
              and b.endTime > :start
            """)
    boolean existsOverlap(@Param("roomId") Long roomId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end,
                          @Param("statuses") Collection<BookingStatus> statuses);

    /** RF-03: salas de una sede ocupadas en un rango. */
    @Query("""
            select distinct b.room.id from Booking b
            where b.room.location.id = :locationId
              and b.status in :statuses
              and b.startTime < :end
              and b.endTime > :start
            """)
    Set<Long> findBusyRoomIds(@Param("locationId") Long locationId,
                              @Param("start") LocalDateTime start,
                              @Param("end") LocalDateTime end,
                              @Param("statuses") Collection<BookingStatus> statuses);

    /** RN-06: reservas activas futuras de un miembro. */
    long countByMember_IdAndStatusInAndStartTimeAfter(Long memberId, Collection<BookingStatus> statuses,
                                                       LocalDateTime now);

    /** RN-07 / RF-10: reservas de un miembro que empiezan dentro de un mes. */
    List<Booking> findByMember_IdAndStartTimeGreaterThanEqualAndStartTimeLessThan(Long memberId,
                                                                                LocalDateTime from,
                                                                                LocalDateTime to);

    // ---------- Consultas con todos los datos de la respuesta (sin N+1) ----------

    @EntityGraph(attributePaths = {"room", "room.location", "member", "items", "items.service"})
    Optional<Booking> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"room", "room.location", "member", "items", "items.service"})
    @Query("select b from Booking b order by b.startTime")
    List<Booking> findAllWithDetails();

    @EntityGraph(attributePaths = {"room", "room.location", "member", "items", "items.service"})
    List<Booking> findByMember_IdOrderByStartTimeAsc(Long memberId);

    @EntityGraph(attributePaths = {"room", "room.location", "member", "items", "items.service"})
    List<Booking> findByRoom_IdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
            Long roomId, LocalDateTime from, LocalDateTime to);

    @EntityGraph(attributePaths = {"room", "room.location", "member", "items", "items.service"})
    List<Booking> findByStatusOrderByStartTimeAsc(BookingStatus status);

    /** Para comprobar el dueño de una reserva sin cargarla completa. */
    @Query("select b.member.id from Booking b where b.id = :id")
    Optional<Long> findMemberIdById(@Param("id") Long id);

    // ---------- RN-12 ----------

    boolean existsByRoom_Id(Long roomId);

    boolean existsByMember_Id(Long memberId);
}
