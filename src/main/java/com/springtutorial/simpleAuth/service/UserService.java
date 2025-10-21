package com.springtutorial.simpleAuth.service;

import com.springtutorial.simpleAuth.model.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface UserService extends UserDetailsService {

    void createUser(String username, String password, List<String> rolesReceived);
    List<User> getAllUsers();

}
