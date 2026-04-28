package com.crio.rentalvdoauth.learnjwtauth.serviceImpl;

import com.crio.rentalvdoauth.learnjwtauth.dto.RentalResponse;
import com.crio.rentalvdoauth.learnjwtauth.entity.Rental;
import com.crio.rentalvdoauth.learnjwtauth.entity.User;
import com.crio.rentalvdoauth.learnjwtauth.entity.Video;
import com.crio.rentalvdoauth.learnjwtauth.exception.RentalLimitExceededException;
import com.crio.rentalvdoauth.learnjwtauth.exception.ResourceNotFoundException;
import com.crio.rentalvdoauth.learnjwtauth.repository.RentalRepository;
import com.crio.rentalvdoauth.learnjwtauth.repository.UserRepository;
import com.crio.rentalvdoauth.learnjwtauth.service.RentalService;
import com.crio.rentalvdoauth.learnjwtauth.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RentalServiceImpl implements RentalService {
    
    private static final int MAX_ACTIVE_RENTALS = 2;
    
    @Autowired
    private RentalRepository rentalRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private VideoService videoService;
    
    @Override
    public RentalResponse rentVideo(Long videoId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        
        Video video = videoService.getVideoByIdEntity(videoId);
        
        // Check if user already has active rentals at limit
        Long activeRentalCount = rentalRepository.countActiveRentalsByUser(user.getId());
        if (activeRentalCount >= MAX_ACTIVE_RENTALS) {
            throw new RentalLimitExceededException(
                    "User has reached maximum active rentals limit (" + MAX_ACTIVE_RENTALS + ")");
        }
        
        Rental rental = new Rental();
        rental.setUser(user);
        rental.setVideo(video);
        rental.setRentalDate(LocalDateTime.now());
        rental.setIsActive(true);
        
        Rental savedRental = rentalRepository.save(rental);
        return convertToResponse(savedRental);
    }
    
    @Override
    public RentalResponse returnVideo(Long videoId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        
        Video video = videoService.getVideoByIdEntity(videoId);
        
        // Find active rental for this user and video
        List<Rental> activeRentals = rentalRepository.findByUserAndIsActiveTrue(user);
        Rental rental = activeRentals.stream()
                .filter(r -> r.getVideo().getId().equals(videoId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active rental found for user and video with id: " + videoId));
        
        rental.setIsActive(false);
        rental.setReturnDate(LocalDateTime.now());
        
        Rental updatedRental = rentalRepository.save(rental);
        return convertToResponse(updatedRental);
    }
    
    @Override
    public List<RentalResponse> getUserRentals(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        
        return rentalRepository.findByUser(user).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<RentalResponse> getUserActiveRentals(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        
        return rentalRepository.findByUserAndIsActiveTrue(user).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    private RentalResponse convertToResponse(Rental rental) {
        return new RentalResponse(
                rental.getId(),
                rental.getVideo().getId(),
                rental.getVideo().getTitle(),
                rental.getRentalDate(),
                rental.getReturnDate(),
                rental.getIsActive()
        );
    }
}
