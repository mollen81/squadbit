package com.squadbit.auth.repo;

import com.squadbit.auth.domain.entity.AuthAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuthAccountsRepository extends JpaRepository<AuthAccount, UUID> {
    Optional<AuthAccount> findByEmail(String email);
    Optional<AuthAccount> findByUsername(String username);
    Optional<AuthAccount> findBySteamId(String steamId);
}