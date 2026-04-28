package com.crio.rentalvdoauth.learnjwtauth.controller;

import com.crio.rentalvdoauth.learnjwtauth.dto.RentalResponse;
import com.crio.rentalvdoauth.learnjwtauth.service.RentalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/videos")
public class RentalController {
    
    @Autowired
    private RentalService rentalService;
    
    @PostMapping("/{videoId}/rent")
    public ResponseEntity<RentalResponse> rentVideo(@PathVariable Long videoId) {
        String email = getAuthenticatedUserEmail();
        RentalResponse response = rentalService.rentVideo(videoId, email);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @PostMapping("/{videoId}/return")
    public ResponseEntity<RentalResponse> returnVideo(@PathVariable Long videoId) {
        String email = getAuthenticatedUserEmail();
        RentalResponse response = rentalService.returnVideo(videoId, email);
        return ResponseEntity.ok(response);
    }
    
    private String getAuthenticatedUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}
