package com.coworkhub.business.service.impl;

import com.coworkhub.business.dto.ReservaRequest;
import com.coworkhub.business.dto.ReservaResponse;
import com.coworkhub.business.dto.ServicioItemRequest;
import com.coworkhub.business.exception.BusinessRuleException;
import com.coworkhub.business.exception.BusinessRules;
import com.coworkhub.business.exception.InvalidRequestException;
import com.coworkhub.business.exception.ResourceNotFoundException;
import com.coworkhub.business.service.ReservaService;
import com.coworkhub.business.support.BookingCostCalculator;
import com.coworkhub.business.support.BookingPolicy;
import com.coworkhub.persistence.entity.AdditionalService;
import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingItem;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReservaServiceImpl implements ReservaService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final MemberRepository memberRepository;
    private final AdditionalServiceRepository serviceRepository;
    private final BookingPolicy policy;
    private final BookingCostCalculator costCalculator;
    private final Clock clock;

    public ReservaServiceImpl(BookingRepository bookingRepository, RoomRepository roomRepository,
                              MemberRepository memberRepository, AdditionalServiceRepository serviceRepository,
                              BookingPolicy policy, BookingCostCalculator costCalculator, Clock clock) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.memberRepository = memberRepository;
        this.serviceRepository = serviceRepository;
        this.policy = policy;
        this.costCalculator = costCalculator;
        this.clock = clock;
    }

    /**
     * RF-04. Lo primero que hace la transacción es bloquear la fila de la sala (SELECT ... FOR UPDATE).
     * Si llegan dos solicitudes a la vez para la misma sala, la segunda espera a que la primera termine
     * y, al revisar el cruce, ya ve la reserva guardada: responde 409 RN-01.
     * READ_COMMITTED hace que cada consulta vea lo último confirmado.
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReservaResponse crear(ReservaRequest request) {
        if (request.miembroId() == null) {
            throw new InvalidRequestException("El miembro es obligatorio");
        }
        Room room = roomRepository.findByIdForUpdate(request.salaId())
                .orElseThrow(() -> new ResourceNotFoundException("La sala", request.salaId()));
        Member member = memberRepository.findById(request.miembroId())
                .orElseThrow(() -> new ResourceNotFoundException("El miembro", request.miembroId()));
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime start = request.inicio();
        LocalDateTime end = request.fin();

        policy.validateDuration(start, end);                                   // RN-02
        policy.validateSchedule(room.getLocation(), start, end, now);           // RN-03
        policy.validateRoom(room, request.asistentes());                        // RN-04
        policy.validateMember(member);                                          // RN-05
        policy.validateActiveBookings(member,                                   // RN-06
                bookingRepository.countByMember_IdAndStatusInAndStartTimeAfter(member.getId(), BookingStatus.ACTIVE, now));
        if (bookingRepository.existsOverlap(room.getId(), start, end, BookingStatus.ACTIVE)) {  // RN-01
            throw new BusinessRuleException(BusinessRules.RN_01, "La sala ya está reservada en ese horario");
        }

        Booking booking = new Booking(room, member, start, end, request.asistentes());
        booking.assignRoomCost(costCalculator.roomCost(member, room, start, end));   // RN-07
        for (ServicioItemRequest item : request.serviciosOrEmpty()) {
            booking.addService(findService(item.servicioId()), item.cantidad());
        }
        return ReservaResponse.from(bookingRepository.save(booking));
    }

    @Override
    public ReservaResponse obtener(Long id) {
        return ReservaResponse.from(find(id));
    }

    @Override
    public List<ReservaResponse> listar(Long miembroId, Long salaId, LocalDate fecha, BookingStatus estado) {
        List<Booking> bookings;
        if (miembroId != null) {
            bookings = bookingRepository.findByMember_IdOrderByStartTimeAsc(miembroId);
        } else if (salaId != null) {
            if (fecha == null) {
                throw new InvalidRequestException("Para filtrar por sala también se necesita la fecha");
            }
            bookings = bookingRepository.findByRoom_IdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
                    salaId, fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay());
        } else if (estado != null) {
            bookings = bookingRepository.findByStatusOrderByStartTimeAsc(estado);
        } else {
            bookings = bookingRepository.findAllWithDetails();
        }
        return bookings.stream().map(ReservaResponse::from).toList();
    }

    /** RF-06. Si el servicio ya estaba en la reserva, se suma la cantidad. */
    @Override
    @Transactional
    public ReservaResponse agregarServicio(Long id, ServicioItemRequest request) {
        Booking booking = find(id);
        policy.validateServicesEditable(booking);                               // RN-10
        booking.addService(findService(request.servicioId()), request.cantidad());
        return ReservaResponse.from(booking);
    }

    @Override
    @Transactional
    public void quitarServicio(Long id, Long servicioId) {
        Booking booking = find(id);
        policy.validateServicesEditable(booking);                               // RN-10
        BookingItem item = booking.findItem(servicioId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "La reserva " + id + " no tiene el servicio " + servicioId));
        booking.removeItem(item);
    }

    @Override
    @Transactional
    public ReservaResponse confirmar(Long id) {
        return changeStatus(id, BookingStatus.CONFIRMED);
    }

    /** RF-08: aplica RN-08 y devuelve el cargo en cargoCancelacion. */
    @Override
    @Transactional
    public ReservaResponse cancelar(Long id) {
        Booking booking = find(id);
        policy.validateTransition(booking, BookingStatus.CANCELLED);           // RN-09
        BigDecimal fee = policy.cancellationFee(booking, LocalDateTime.now(clock));  // RN-08
        booking.cancel(fee);
        return ReservaResponse.from(booking);
    }

    @Override
    @Transactional
    public ReservaResponse completar(Long id) {
        return changeStatus(id, BookingStatus.COMPLETED);
    }

    private ReservaResponse changeStatus(Long id, BookingStatus target) {
        Booking booking = find(id);
        policy.validateTransition(booking, target);                            // RN-09
        booking.changeStatus(target);
        return ReservaResponse.from(booking);
    }

    private Booking find(Long id) {
        return bookingRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La reserva", id));
    }

    private AdditionalService findService(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El servicio adicional", id));
    }
}
