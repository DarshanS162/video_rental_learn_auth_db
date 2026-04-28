package com.crio.rentalvdoauth.learnjwtauth;

import com.crio.rentalvdoauth.learnjwtauth.dto.LoginRequest;
import com.crio.rentalvdoauth.learnjwtauth.dto.LoginResponse;
import com.crio.rentalvdoauth.learnjwtauth.dto.RegisterRequest;
import com.crio.rentalvdoauth.learnjwtauth.entity.Role;
import com.crio.rentalvdoauth.learnjwtauth.entity.User;
import com.crio.rentalvdoauth.learnjwtauth.exception.EmailAlreadyExistsException;
import com.crio.rentalvdoauth.learnjwtauth.repository.UserRepository;
import com.crio.rentalvdoauth.learnjwtauth.service.AuthService;
import com.crio.rentalvdoauth.learnjwtauth.serviceImpl.AuthServiceImpl;
import com.crio.rentalvdoauth.learnjwtauth.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceTests {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private JwtUtil jwtUtil;
    
    @InjectMocks
    private AuthServiceImpl authService;
    
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    public void testRegisterUserSuccess() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@example.com");
        request.setPassword("password123");
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setRole(Role.CUSTOMER);
        
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        
        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail("test@example.com");
        savedUser.setPassword("hashedPassword");
        savedUser.setFirstName("John");
        savedUser.setLastName("Doe");
        savedUser.setRole(Role.CUSTOMER);
        
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        
        User result = authService.register(request);
        
        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        assertEquals("John", result.getFirstName());
        verify(userRepository, times(1)).save(any(User.class));
    }
    
    @Test
    public void testRegisterUserWithDuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@example.com");
        request.setPassword("password123");
        request.setFirstName("John");
        request.setLastName("Doe");
        
        User existingUser = new User();
        existingUser.setEmail("test@example.com");
        
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(existingUser));
        
        assertThrows(EmailAlreadyExistsException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    public void testLoginSuccess() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("password123");
        
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPassword("hashedPassword");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setRole(Role.CUSTOMER);
        
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("test@example.com")).thenReturn("jwtToken");
        
        LoginResponse response = authService.login(request);
        
        assertNotNull(response);
        assertEquals("jwtToken", response.getToken());
        assertEquals("test@example.com", response.getEmail());
    }
    
    @Test
    public void testLoginInvalidPassword() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("wrongPassword");
        
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("hashedPassword");
        
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "hashedPassword")).thenReturn(false);
        
        assertThrows(RuntimeException.class, () -> authService.login(request));
    }
    
    @Test
    public void testRegisterDefaultRoleToCustomer() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@example.com");
        request.setPassword("password123");
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setRole(null); // Not specified
        
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        
        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail("test@example.com");
        savedUser.setPassword("hashedPassword");
        savedUser.setFirstName("John");
        savedUser.setLastName("Doe");
        savedUser.setRole(Role.CUSTOMER);
        
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        
        User result = authService.register(request);
        
        assertNotNull(result);
        assertEquals(Role.CUSTOMER, result.getRole());
    }
}
