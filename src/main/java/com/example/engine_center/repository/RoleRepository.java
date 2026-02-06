package com.example.engine_center.repository;

import com.example.engine_center.entity.permission.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByCodeAndDeletedFalse(String code);

    Optional<Role> findByIdAndDeletedFalse(Long id);
}
