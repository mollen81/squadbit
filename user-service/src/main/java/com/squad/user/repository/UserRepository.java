package com.squad.user.repository;

import com.squad.user.domain.entity.User;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findById(@NonNull UUID id);

    Optional<User> findByUsername(@NonNull String username);

    Optional<User> findByEmail(@NonNull String email);

    Optional<User> findBySteamId(@NonNull String steamId);

    boolean existsByEmail(@NonNull UUID uuid);

    boolean existsByUsername(@NonNull String username);
}
