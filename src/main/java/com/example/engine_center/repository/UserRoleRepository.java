package com.example.engine_center.repository;

import com.example.engine_center.entity.permission.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    List<UserRole> findByUserIdAndDeletedFalse(String userId);

    void deleteByUserIdAndRoleId(String userId, Long roleId);
}
