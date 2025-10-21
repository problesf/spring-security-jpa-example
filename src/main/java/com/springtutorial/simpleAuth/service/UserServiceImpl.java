package com.springtutorial.simpleAuth.service;

import com.springtutorial.simpleAuth.model.Role;
import com.springtutorial.simpleAuth.model.User;
import com.springtutorial.simpleAuth.repository.RoleRepository;
import com.springtutorial.simpleAuth.repository.UserRepository;
import com.springtutorial.simpleAuth.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service("userService")
public class UserServiceImpl implements UserService{

    @Autowired
    public UserRepository userRepository;
    @Autowired
    public RoleRepository roleRepository;

    @Autowired
    public PasswordEncoder passwordEncoder;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Optional<User> userOptional = userRepository.findByUsername(username);
        if(!userOptional.isPresent()){
            throw  new UsernameNotFoundException("Invalid credentials");
        }
        return UserPrincipal.from(userOptional.get());
    }


    @Override
    public void createUser(String username, String password, List<String> rolesReceived) {
        String hashedPassword = passwordEncoder.encode(password);
        List<Role> roles = new ArrayList<>();
        for(String roleReceived : rolesReceived){
            Role role = roleRepository.findByName(roleReceived);
            if(role != null){
                roles.add(role);
            }
        }
        User user = new User(null,username,hashedPassword,true,roles);
        userRepository.save(user);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
