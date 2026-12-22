package com.squad.user.service;

import com.squad.user.domain.dto.CreateUserDto;
import com.squad.user.domain.dto.UserDto;
import com.squad.user.domain.entity.User;
import com.squad.user.kafka.dto.UserRegisteredEvent;
import com.squad.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public void createUser(CreateUserDto dto) {
        int inserted = userRepository.insertIfNotExists(
                dto.id(),
                dto.username(),
                dto.steamId(),
                dto.avatarUrl());

        if(inserted == 0) {
            log.debug("User {} already exists, skipping duplicate event", dto.id());
        }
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
                entity.getAvatarUrl(),
                entity.getCreatedAt(),
                entity.getLastLoginAt()
        );
    }
}
