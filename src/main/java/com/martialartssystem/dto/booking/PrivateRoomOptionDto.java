package com.martialartssystem.dto.booking;

import com.martialartssystem.enums.RoomType;

public record PrivateRoomOptionDto(
        Long id,
        String code,
        String name,
        RoomType roomType
) {
}
