package org.example.karaoke.service;

import org.example.karaoke.dto.RoomDto;
import org.example.karaoke.entity.Room;
import org.example.karaoke.entity.User;
import org.example.karaoke.entity.UserRole;
import org.example.karaoke.exception.AccessDeniedException;
import org.example.karaoke.exception.RoomNotFoundException;
import org.example.karaoke.exception.UserNotFoundException;
import org.example.karaoke.mapper.RoomMapper;
import org.example.karaoke.repository.RoomRepository;
import org.example.karaoke.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final RoomMapper roomMapper;

    @Transactional(readOnly = true)
    public List<RoomDto> getAllRooms() {
        return roomRepository.findAll().stream().map(roomMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public RoomDto getRoom(Long id) {
        Room room = roomRepository.findById(id).orElseThrow(RoomNotFoundException::new);
        return roomMapper.toDto(room);
    }

    @Transactional
    public RoomDto createRoom(User currentUser, RoomDto dto) {
        checkAdmin(currentUser);
        Room room = roomMapper.toEntity(dto);
        return roomMapper.toDto(roomRepository.save(room));
    }

    @Transactional
    public RoomDto updateRoom(User currentUser, Long roomId, RoomDto dto) {
        checkAdmin(currentUser);
        Room room = roomRepository.findById(roomId).orElseThrow(RoomNotFoundException::new);

        room.setName(dto.getName());
        room.setCapacity(dto.getCapacity());
        room.setFeatures(dto.getFeatures());
        room.setPricePerHour(dto.getPricePerHour());
        room.setDeposit(dto.getDeposit());
        room.setRating(dto.getRating());
        room.setDescription(dto.getDescription());
        room.setEquipment(dto.getEquipment());

        return roomMapper.toDto(roomRepository.save(room));
    }

    @Transactional
    public void deleteRoom(User currentUser, Long roomId) {
        checkAdmin(currentUser);
        Room room = roomRepository.findById(roomId).orElseThrow(RoomNotFoundException::new);
        roomRepository.delete(room);
    }

    private void checkAdmin(User currentUser) {
        User user = userRepository.findById(currentUser.getId()).orElseThrow(UserNotFoundException::new);
        if (user.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException("Доступ запрещён");
        }
    }

}
