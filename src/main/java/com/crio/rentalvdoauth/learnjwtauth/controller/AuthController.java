package com.crio.rentalvdoauth.learnjwtauth.controller;

import com.crio.rentalvdoauth.learnjwtauth.dto.LoginRequest;
import com.crio.rentalvdoauth.learnjwtauth.dto.LoginResponse;
import com.crio.rentalvdoauth.learnjwtauth.dto.RegisterRequest;
import com.crio.rentalvdoauth.learnjwtauth.entity.User;
import com.crio.rentalvdoauth.learnjwtauth.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest registerRequest) {
        User user = authService.register(registerRequest);
        return new ResponseEntity<>("User registered successfully. Email: " + user.getEmail(), HttpStatus.CREATED);
    }
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        LoginResponse response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
    }
}
