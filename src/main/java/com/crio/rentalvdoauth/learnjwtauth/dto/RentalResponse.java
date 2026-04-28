package com.crio.rentalvdoauth.learnjwtauth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RentalResponse {
    private Long id;
    private Long videoId;
    private String videoTitle;
    private LocalDateTime rentalDate;
    private LocalDateTime returnDate;
    private Boolean isActive;
}
