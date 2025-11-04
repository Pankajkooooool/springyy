package com.servicenest.repository;

import com.servicenest.model.User;
import com.servicenest.model.enums.UserRole;
import com.servicenest.model.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    Page<User> findByRole(UserRole role, Pageable pageable);
    
    Page<User> findByStatus(UserStatus status, Pageable pageable);
    
    Page<User> findByRoleAndStatus(UserRole role, UserStatus status, Pageable pageable);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(@Param("role") UserRole role);
    
    @Query("SELECT u FROM User u WHERE u.name LIKE %:name% OR u.email LIKE %:email%")
    Page<User> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
        @Param("name") String name, 
        @Param("email") String email, 
        Pageable pageable
    );
}