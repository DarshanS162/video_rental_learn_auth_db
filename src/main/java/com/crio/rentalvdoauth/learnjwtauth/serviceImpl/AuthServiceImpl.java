package com.crio.rentalvdoauth.learnjwtauth.serviceImpl;

import com.crio.rentalvdoauth.learnjwtauth.dto.LoginRequest;
import com.crio.rentalvdoauth.learnjwtauth.dto.LoginResponse;
import com.crio.rentalvdoauth.learnjwtauth.dto.RegisterRequest;
import com.crio.rentalvdoauth.learnjwtauth.entity.Role;
import com.crio.rentalvdoauth.learnjwtauth.entity.User;
import com.crio.rentalvdoauth.learnjwtauth.exception.EmailAlreadyExistsException;
import com.crio.rentalvdoauth.learnjwtauth.repository.UserRepository;
import com.crio.rentalvdoauth.learnjwtauth.service.AuthService;
import com.crio.rentalvdoauth.learnjwtauth.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public User register(RegisterRequest registerRequest) {
        // Check if email already exists
        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("Email already registered: " + registerRequest.getEmail());
        }
        
        User user = new User();
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        
        // Set role to CUSTOMER if not specified, otherwise use provided role
        Role role = registerRequest.getRole() != null ? registerRequest.getRole() : Role.CUSTOMER;
        user.setRole(role);
        
        return userRepository.save(user);
    }
    
    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));
        
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }
        
        String token = jwtUtil.generateToken(loginRequest.getEmail());
        
        return new LoginResponse(
                token,
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole().toString()
        );
    }
}
