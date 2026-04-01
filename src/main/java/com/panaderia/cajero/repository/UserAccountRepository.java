package com.panaderia.cajero.repository;

import com.panaderia.cajero.model.UserAccount;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByUsernameAndActiveTrue(String username);
}
