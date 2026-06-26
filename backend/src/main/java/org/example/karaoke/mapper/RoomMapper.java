package org.example.karaoke.mapper;

import org.example.karaoke.dto.RoomDto;
import org.example.karaoke.entity.Room;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(componentModel = "spring")
public interface RoomMapper {

    RoomDto toDto(Room room);

    Room toEntity(RoomDto roomDto);

    List<RoomDto> toDtoList(List<Room> rooms);
}