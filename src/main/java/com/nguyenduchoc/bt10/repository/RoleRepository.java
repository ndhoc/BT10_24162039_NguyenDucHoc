package com.nguyenduchoc.bt10.repository;

import com.nguyenduchoc.bt10.entity.Role;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}

