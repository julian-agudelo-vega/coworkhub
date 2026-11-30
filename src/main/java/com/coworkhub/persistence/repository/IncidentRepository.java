package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Incident;
import com.coworkhub.persistence.entity.IncidentType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    boolean existsByBooking_Id(Long bookingId);

    /** Incidencias de una sala, con su reserva en la misma consulta (sin N+1). */
    @EntityGraph(attributePaths = "booking")
    List<Incident> findByBooking_Room_IdOrderByCreatedAtAsc(Long roomId);

    /** Cantidad de incidencias de una sala agrupadas por tipo. */
    @Query("""
            select i.type as type, count(i) as total from Incident i
            where i.booking.room.id = :roomId
            group by i.type
            order by i.type
            """)
    List<TypeCount> countByTypeForRoom(@Param("roomId") Long roomId);

    interface TypeCount {
        IncidentType getType();

        Long getTotal();
    }
}
