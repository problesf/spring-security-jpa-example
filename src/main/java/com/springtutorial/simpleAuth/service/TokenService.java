package com.springtutorial.simpleAuth.service;

import org.springframework.security.core.Authentication;

public interface TokenService {

    public String generateAccessToken(Authentication auth);
}
