package com.syncmyworldcup.repository;

import com.syncmyworldcup.model.UserAccount;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByGoogleId(String googleId);

    Optional<UserAccount> findByEmail(String email);
}
