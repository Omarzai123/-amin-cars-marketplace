package com.amincars.repository;

import com.amincars.domain.user.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByEmail(String email);
    Optional<UserAccount> findByPhone(String phone);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);

    @Query("SELECT u FROM UserAccount u LEFT JOIN FETCH u.roles WHERE u.email = :email")
    Optional<UserAccount> findByEmailWithRoles(@Param("email") String email);
}
