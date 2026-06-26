package org.example.karaoke.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RoomDto {
    private Long id;
    private String name;
    private Integer capacity;
    private String features;
    private Integer pricePerHour;
    private Integer deposit;
    private BigDecimal rating;
    private String description;
    private String equipment;
}
