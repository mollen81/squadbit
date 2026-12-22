package com.squad.user.repository;

import com.squad.user.domain.entity.User;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    @Modifying
    @Query(value = """
        INSERT INTO users(id, username, steam_id, avatar_url)
        VALUES (:id, :username, :steamId, :avatarUrl)
        ON CONFLICT (id) DO NOTHING""", nativeQuery = true)
    int insertIfNotExists(
            @Param("id") UUID id,
            @Param("username") String username,
            @Param("steamId") String steamId,
            @Param("avatarUrl") String avatarUrl
    );

    Optional<User> findById(@NonNull UUID id);

    Optional<User> findByUsername(@NonNull String username);

    Optional<User> findBySteamId(@NonNull String steamId);

    boolean existsByUsername(@NonNull String username);
}
