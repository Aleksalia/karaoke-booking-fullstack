package org.example.karaoke.controller;

import org.example.karaoke.dto.RoomDto;
import org.example.karaoke.entity.User;
import org.example.karaoke.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {
    private final RoomService roomService;

    @GetMapping
    public List<RoomDto> getAllRooms() {
        return roomService.getAllRooms();
    }

    @GetMapping("/{id}")
    public RoomDto getRoom(@PathVariable Long id) {
        return roomService.getRoom(id);
    }

    @PostMapping
    public RoomDto createRoom(@AuthenticationPrincipal User currentUser,
                              @RequestBody RoomDto dto) {
        return roomService.createRoom(currentUser, dto);
    }

    @PutMapping("/{id}")
    public RoomDto updateRoom(@AuthenticationPrincipal User currentUser,
                              @PathVariable Long id,
                              @RequestBody RoomDto dto) {
        return roomService.updateRoom(currentUser, id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteRoom(@AuthenticationPrincipal User currentUser,
                           @PathVariable Long id) {
        roomService.deleteRoom(currentUser, id);
    }
}
