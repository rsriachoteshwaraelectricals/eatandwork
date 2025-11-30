package com.eat_and_work.auth_service.repository;


import com.eat_and_work.auth_service.enitity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByMobile(String mobile);
    boolean existsByEmail(String email);
    long countByTenantId(Long tenantId);

}