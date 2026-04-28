package com.crio.rentalvdoauth.learnjwtauth.service;

import com.crio.rentalvdoauth.learnjwtauth.dto.RentalResponse;
import com.crio.rentalvdoauth.learnjwtauth.entity.Rental;

import java.util.List;

public interface RentalService {
    RentalResponse rentVideo(Long videoId, String email);
    RentalResponse returnVideo(Long videoId, String email);
    List<RentalResponse> getUserRentals(String email);
    List<RentalResponse> getUserActiveRentals(String email);
}
