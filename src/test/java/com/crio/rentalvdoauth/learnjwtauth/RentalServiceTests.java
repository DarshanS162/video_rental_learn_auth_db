package com.crio.rentalvdoauth.learnjwtauth;

import com.crio.rentalvdoauth.learnjwtauth.dto.RentalResponse;
import com.crio.rentalvdoauth.learnjwtauth.entity.Rental;
import com.crio.rentalvdoauth.learnjwtauth.entity.Role;
import com.crio.rentalvdoauth.learnjwtauth.entity.User;
import com.crio.rentalvdoauth.learnjwtauth.entity.Video;
import com.crio.rentalvdoauth.learnjwtauth.exception.RentalLimitExceededException;
import com.crio.rentalvdoauth.learnjwtauth.repository.RentalRepository;
import com.crio.rentalvdoauth.learnjwtauth.repository.UserRepository;
import com.crio.rentalvdoauth.learnjwtauth.service.VideoService;
import com.crio.rentalvdoauth.learnjwtauth.serviceImpl.RentalServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class RentalServiceTests {
    
    @Mock
    private RentalRepository rentalRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private VideoService videoService;
    
    @InjectMocks
    private RentalServiceImpl rentalService;
    
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    public void testRentVideoSuccess() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setRole(Role.CUSTOMER);
        
        Video video = new Video();
        video.setId(1L);
        video.setTitle("Test Movie");
        video.setAvailable(true);
        
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(videoService.getVideoByIdEntity(1L)).thenReturn(video);
        when(rentalRepository.countActiveRentalsByUser(1L)).thenReturn(0L);
        
        Rental rental = new Rental();
        rental.setId(1L);
        rental.setUser(user);
        rental.setVideo(video);
        rental.setRentalDate(LocalDateTime.now());
        rental.setIsActive(true);
        
        when(rentalRepository.save(any(Rental.class))).thenReturn(rental);
        
        RentalResponse response = rentalService.rentVideo(1L, "test@example.com");
        
        assertNotNull(response);
        assertEquals(1L, response.getVideoId());
        assertTrue(response.getIsActive());
        verify(rentalRepository, times(1)).save(any(Rental.class));
    }
    
    @Test
    public void testRentVideoExceedsLimit() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        
        Video video = new Video();
        video.setId(1L);
        video.setTitle("Test Movie");
        
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(videoService.getVideoByIdEntity(1L)).thenReturn(video);
        when(rentalRepository.countActiveRentalsByUser(1L)).thenReturn(2L);
        
        assertThrows(RentalLimitExceededException.class, 
                () -> rentalService.rentVideo(1L, "test@example.com"));
        verify(rentalRepository, never()).save(any(Rental.class));
    }
    
    @Test
    public void testReturnVideoSuccess() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        
        Video video = new Video();
        video.setId(1L);
        video.setTitle("Test Movie");
        
        Rental rental = new Rental();
        rental.setId(1L);
        rental.setUser(user);
        rental.setVideo(video);
        rental.setRentalDate(LocalDateTime.now());
        rental.setIsActive(true);
        
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(videoService.getVideoByIdEntity(1L)).thenReturn(video);
        when(rentalRepository.findByUserAndIsActiveTrue(user)).thenReturn(Arrays.asList(rental));
        when(rentalRepository.save(any(Rental.class))).thenReturn(rental);
        
        RentalResponse response = rentalService.returnVideo(1L, "test@example.com");
        
        assertNotNull(response);
        verify(rentalRepository, times(1)).save(any(Rental.class));
    }
    
    @Test
    public void testGetUserRentals() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        
        Video video = new Video();
        video.setId(1L);
        video.setTitle("Test Movie");
        
        Rental rental = new Rental();
        rental.setId(1L);
        rental.setUser(user);
        rental.setVideo(video);
        rental.setRentalDate(LocalDateTime.now());
        rental.setIsActive(true);
        
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(rentalRepository.findByUser(user)).thenReturn(Arrays.asList(rental));
        
        List<RentalResponse> responses = rentalService.getUserRentals("test@example.com");
        
        assertNotNull(responses);
        assertEquals(1, responses.size());
    }
}
