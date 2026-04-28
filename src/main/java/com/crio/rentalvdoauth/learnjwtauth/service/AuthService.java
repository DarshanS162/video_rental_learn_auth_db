package com.crio.rentalvdoauth.learnjwtauth.service;

import com.crio.rentalvdoauth.learnjwtauth.dto.LoginRequest;
import com.crio.rentalvdoauth.learnjwtauth.dto.LoginResponse;
import com.crio.rentalvdoauth.learnjwtauth.dto.RegisterRequest;
import com.crio.rentalvdoauth.learnjwtauth.entity.User;

public interface AuthService {
    User register(RegisterRequest registerRequest);
    LoginResponse login(LoginRequest loginRequest);
}
