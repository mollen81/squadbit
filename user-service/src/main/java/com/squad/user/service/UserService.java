package com.squad.user.service;

import com.squad.user.domain.dto.UserDto;
import com.squad.user.domain.entity.User;
import com.squad.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(
                () -> new IllegalArgumentException("User with email " + email + " not found")
        );
    }

    public UserDto getUserDtoById(UUID id) {
        return mapToUserDto(userRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("User with id " + id + " not found"))
        );
    }

    public UserDto getUserDtoByUsername(String username) {
        return mapToUserDto(userRepository.findByUsername(username).orElseThrow(
                () -> new IllegalArgumentException("User with username " + username + " not found"))
        );
    }

    public UserDto getUserDtoBySteamId(String steamId) {
        return mapToUserDto(userRepository.findBySteamId(steamId).orElseThrow(
                () -> new IllegalArgumentException("User with steamId" + steamId + " not found"))
        );
    }


    private UserDto mapToUserDto(User entity) {
        return new UserDto(
                entity.getId(),
                entity.getSteamId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getAvatarUrl(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getLastLoginAt()
        );
    }
}
