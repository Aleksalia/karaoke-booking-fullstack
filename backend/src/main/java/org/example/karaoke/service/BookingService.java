package org.example.karaoke.service;

import org.example.karaoke.dto.BookingDto;
import org.example.karaoke.dto.BookingRequest;
import org.example.karaoke.entity.Booking;
import org.example.karaoke.entity.BookingStatus;
import org.example.karaoke.entity.Room;
import org.example.karaoke.entity.User;
import org.example.karaoke.entity.UserRole;
import org.example.karaoke.exception.*;
import org.example.karaoke.mapper.BookingMapper;
import org.example.karaoke.repository.BookingRepository;
import org.example.karaoke.repository.RoomRepository;
import org.example.karaoke.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final PartyNotificationService partyNotificationService;
    private final UserCacheService userCacheService;
    private final BookingMapper bookingMapper;


    @Transactional
    public BookingDto createBooking(User currentUser, BookingRequest request) {
        User user = userRepository.findById(currentUser.getId()).orElseThrow(UserNotFoundException::new);
        if (user.getRole() != UserRole.USER) {
            throw new AccessDeniedException("Создавать бронирование может только USER");
        }

        Room room = roomRepository.findById(request.getRoomId()).orElseThrow(RoomNotFoundException::new);
        validateBookingRequest(request, room);
        checkTimeConflict(request);

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setUser(user);
        booking.setBookingDate(request.getBookingDate());
        booking.setStartTime(request.getStartTime());
        booking.setDurationHours(request.getDurationHours());
        booking.setGuests(request.getGuests());
        booking.setStatus(BookingStatus.PENDING);
        booking.setTotalPrice(room.getPricePerHour() * request.getDurationHours());
        booking.setSpecialRequests(request.getSpecialRequests());

        Booking savedBooking = bookingRepository.save(booking);

        //лист букингов одна штука

//        List<Booking> bookings = bookingRepository.findByBookingDate(request.getBookingDate());
//        if (bookings.size()>1){
//            throw new BookingTimeConflictException("Два бронирования на одинаковое время");
//        }
//
        if (bookingRepository.existsByBookingDate(booking.getBookingDate())){
            throw new BookingTimeConflictException("Два бронирования на одинаковое время");
        }

        int bonus = savedBooking.getTotalPrice() * 5 / 100;
        int currentBonus = user.getBonusPoints();
        int newBonus = currentBonus + bonus;
        userCacheService.updateBonusPoints(user.getId(), newBonus);
        user.setBonusPoints(newBonus);


        userRepository.save(user);

        partyNotificationService.notifyBookingCreated(savedBooking);
        return bookingMapper.toDto(savedBooking);
    }

    @Transactional(readOnly = true)
    public List<BookingDto> getAllBookings(User currentUser) {
        checkAdmin(currentUser);
        return bookingMapper.toDtoList(bookingRepository.findAll());
    }


    @Transactional(readOnly = true)
    public List<BookingDto> getActiveBookingsByRoomAndDate(Long roomId, LocalDate date) {
        roomRepository.findById(roomId).orElseThrow(RoomNotFoundException::new);

        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);

        return bookingRepository.findByRoomIdAndStatusIn(roomId, activeStatuses()).stream()
                .filter(booking -> intersectsDay(booking, dayStart, dayEnd))
                .map(bookingMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookingDto> getBookingsByUser(User currentUser, Long userId) {
        User userFromDb = userRepository.findById(currentUser.getId()).orElseThrow(UserNotFoundException::new);

        if (userFromDb.getRole() != UserRole.ADMIN && !userFromDb.getId().equals(userId)) {
            throw new AccessDeniedException("Нельзя смотреть чужие бронирования");
        }

        return bookingRepository.findByUserId(userId).stream().map(bookingMapper::toDto).toList();
    }

    @Transactional
    public void cancelBooking(User currentUser, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(BookingNotFoundException::new);
        User userFromDb = userRepository.findById(currentUser.getId()).orElseThrow(UserNotFoundException::new);

        if (userFromDb.getRole() != UserRole.ADMIN && !booking.getUser().getId().equals(userFromDb.getId())) {
            throw new AccessDeniedException("Доступ запрещён");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    @Transactional
    public BookingDto changeStatus(User currentUser, Long bookingId, BookingStatus status) {
        checkAdmin(currentUser);
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(BookingNotFoundException::new);
        booking.setStatus(status);
        return bookingMapper.toDto(bookingRepository.save(booking));
    }

    @Transactional
    public void addBonus(User currentUser, Long userId, Integer amount) {
        checkAdmin(currentUser);
        User user = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
        user.setBonusPoints(user.getBonusPoints() + amount);
        userRepository.save(user);
    }

    @Transactional
    public void removeBonus(User currentUser, Long userId, Integer amount) {
        checkAdmin(currentUser);
        User user = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
        user.setBonusPoints(Math.max(0, user.getBonusPoints() - amount));
        userRepository.save(user);
    }

    private void validateBookingRequest(BookingRequest request, Room room) {
        if (request.getDurationHours() == null || request.getDurationHours() < 1 || request.getDurationHours() > 4) {
            throw new IllegalArgumentException("Длительность бронирования должна быть от 1 до 4 часов");
        }
        if (request.getBookingDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Дата бронирования не может быть в прошлом");
        }
        if (request.getGuests() == null || request.getGuests() < 1 || request.getGuests() > room.getCapacity()) {
            throw new IllegalArgumentException("Количество гостей не подходит для выбранной комнаты");
        }
        if (request.getBookingDate() == null || request.getStartTime() == null) {
            throw new IllegalArgumentException("Нужно выбрать дату и время бронирования");
        }
    }

    private void checkTimeConflict(BookingRequest request) {
        LocalDateTime newStart = LocalDateTime.of(request.getBookingDate(), request.getStartTime());
        LocalDateTime newEnd = newStart.plusHours(request.getDurationHours());

        List<Booking> bookings = bookingRepository.findByRoomIdAndStatusIn(request.getRoomId(), activeStatuses());
        for (Booking booking : bookings) {
            if (intersects(booking, newStart, newEnd)) {
                throw new BookingTimeConflictException();
            }
        }
    }

    private List<BookingStatus> activeStatuses() {
        return List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);
    }

    private boolean intersectsDay(Booking booking, LocalDateTime dayStart, LocalDateTime dayEnd) {
        LocalDateTime existingStart = LocalDateTime.of(booking.getBookingDate(), booking.getStartTime());
        LocalDateTime existingEnd = existingStart.plusHours(booking.getDurationHours());
        return existingStart.isBefore(dayEnd) && existingEnd.isAfter(dayStart);
    }

    private boolean intersects(Booking booking, LocalDateTime newStart, LocalDateTime newEnd) {
        LocalDateTime existingStart = LocalDateTime.of(booking.getBookingDate(), booking.getStartTime());
        LocalDateTime existingEnd = existingStart.plusHours(booking.getDurationHours());
        return newStart.isBefore(existingEnd) && newEnd.isAfter(existingStart);
    }

    private void checkAdmin(User currentUser) {
        User user = userRepository.findById(currentUser.getId()).orElseThrow(UserNotFoundException::new);
        if (user.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException("Доступ запрещён");
        }
    }

//    @Override
//    public AnnotationConfigApplicationContext getBean(){
//        return new BookingService();
//    }
//
//    //сервис проверки баланса. Сделать Аннотацию на проверку бина сервиса
}
