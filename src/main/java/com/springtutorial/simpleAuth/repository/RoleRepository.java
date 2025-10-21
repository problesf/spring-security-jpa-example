package com.springtutorial.simpleAuth.repository;

import com.springtutorial.simpleAuth.model.Role;
import com.springtutorial.simpleAuth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByName(String username);
}
