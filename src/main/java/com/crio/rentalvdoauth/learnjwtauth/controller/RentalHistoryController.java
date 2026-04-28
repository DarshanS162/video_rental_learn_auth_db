package com.crio.rentalvdoauth.learnjwtauth.controller;

import com.crio.rentalvdoauth.learnjwtauth.dto.RentalResponse;
import com.crio.rentalvdoauth.learnjwtauth.service.RentalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/rentals")
public class RentalHistoryController {
    
    @Autowired
    private RentalService rentalService;
    
    @GetMapping
    public ResponseEntity<List<RentalResponse>> getUserRentals() {
        String email = getAuthenticatedUserEmail();
        List<RentalResponse> rentals = rentalService.getUserRentals(email);
        return ResponseEntity.ok(rentals);
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<RentalResponse>> getUserActiveRentals() {
        String email = getAuthenticatedUserEmail();
        List<RentalResponse> rentals = rentalService.getUserActiveRentals(email);
        return ResponseEntity.ok(rentals);
    }
    
    private String getAuthenticatedUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}
