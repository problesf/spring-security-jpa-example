package com.springtutorial.simpleAuth.controller;

import com.springtutorial.simpleAuth.dto.LoginRequest;
import com.springtutorial.simpleAuth.dto.LoginResult;
import com.springtutorial.simpleAuth.dto.RegisterRequest;
import com.springtutorial.simpleAuth.service.TokenService;
import com.springtutorial.simpleAuth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    public AuthenticationManager authManager;

    @Autowired
    public UserService userService;

    @Autowired
    public TokenService tokenService;

    @Autowired
    public JwtDecoder decoder;
    @PostMapping("/login")
    public ResponseEntity<LoginResult> login(@RequestBody LoginRequest req) {
        try {
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword());
            Authentication authentication = authManager.authenticate(authToken); 
            String token = tokenService.generateAccessToken(authentication);
            return ResponseEntity.ok(new LoginResult(token));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Boolean> register(@RequestBody RegisterRequest req) {
        try {
            userService.createUser(req.getUsername(), req.getPassword(), Arrays.asList("USER"));
            return ResponseEntity.ok(true);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(false);
        }

    }
    @PostMapping("/verify")
    public Map<String, Object> verify(@RequestParam String token) {
        var jwt = decoder.decode(token); 
        return Map.of("sub", jwt.getSubject(), "exp", jwt.getExpiresAt(), "claims", jwt.getClaims());
    }

}
