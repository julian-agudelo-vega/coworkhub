package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    /** Listado sin N+1: la sede y el equipamiento se traen en la misma consulta. */
    @EntityGraph(attributePaths = {"location", "equipment"})
    @Query("select r from Room r order by r.id")
    List<Room> findAllWithDetails();

    @EntityGraph(attributePaths = {"location", "equipment"})
    List<Room> findByLocation_IdOrderByIdAsc(Long locationId);

    @EntityGraph(attributePaths = {"location", "equipment"})
    Optional<Room> findWithDetailsById(Long id);

    /** Salas activas de una sede con capacidad suficiente (RF-03). */
    @EntityGraph(attributePaths = {"location", "equipment"})
    List<Room> findByLocation_IdAndActiveTrueAndCapacityGreaterThanEqualOrderByIdAsc(Long locationId, int capacity);

    /**
     * Bloquea la fila de la sala (SELECT ... FOR UPDATE) hasta que termine la transacción.
     * Dos reservas simultáneas de la misma sala quedan en fila (RN-01).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);

    boolean existsByLocation_Id(Long locationId);

    boolean existsByEquipment_Id(Long equipmentId);

    boolean existsByLocation_IdAndNameIgnoreCase(Long locationId, String name);

    boolean existsByLocation_IdAndNameIgnoreCaseAndIdNot(Long locationId, String name, Long id);
}
