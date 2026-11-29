package com.squad.user.service;

import com.squad.user.client.SteamWebApiClient;
import com.squad.user.domain.entity.User;
import com.squad.user.grpc.ResolveSteamAuthResponse;
import com.squad.user.kafka.UserEventProducer;
import com.squad.user.kafka.event.UserRegisteredEvent;
import com.squad.user.repository.UserRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final UserService userService;
    private final SteamOpenIdValidator steamOpenIdValidator;
    private final SteamWebApiClient steamWebApiClient;
    private final UserEventProducer userEventProducer;
    private final JwtService jwtService;


    public void registerUser(String email, String rawPassword) {
        String encodedPassword = passwordEncoder.encode(rawPassword);

        User user = new User();
        user.setEmail(email);
        user.setPassword(encodedPassword);

        // TODO - mail verification (spring mail verification) and registration mail confirmation (new mail-service)

        userRepository.save(user);
    }

    public String authUser(String email, String rawPassword) {
        String encodedPassword = passwordEncoder.encode(rawPassword);

        User user = userService.getUserByEmail(email);

        if(user == null) {
            return "User with email " + email + " not exists. Check it or register.";
        }

        if(!encodedPassword.matches(user.getPassword())) {
            return "Password incorrect. Try again.";
        }

        return "Authentication done successfully";
    }

    public void resolveSteamAuth(com.squad.user.grpc.ResolveSteamAuthRequest request, StreamObserver<ResolveSteamAuthResponse> responseObserver) {
        try {
            String steamId = steamOpenIdValidator.validateAndExtractSteamId(request.getOpenidParamsMap());

            Optional<User> userOpt = userRepository.findBySteamId(steamId);
            User user;
            boolean isNewUser = false;

            // SteamApi
            SteamWebApiClient.SteamProfile profile = steamWebApiClient.fetchUserProfile(steamId);

            if (userOpt.isEmpty()) {
                // Registration
                user = User.builder()
                        .steamId(steamId)
                        .username(profile.displayName())
                        .avatarUrl(profile.avatarUrl())
                        .build();

                user = userRepository.save(user);
                isNewUser = true;
                log.info("New user is registered, UUID: {}, Ник: {}", user.getId(), user.getUsername());

                // Kafka -> BattleMetrics
                UserRegisteredEvent event = UserRegisteredEvent.builder()
                        .userId(user.getId())
                        .steamId(steamId)
                        .timestamp(System.currentTimeMillis())
                        .build();
                userEventProducer.sendUserRegisteredEvent(event);
            }
            else {
                // Auth
                user = userOpt.get();
                user.setUsername(profile.displayName());
                user.setAvatarUrl(profile.avatarUrl());
                user.setLastLoginAt(OffsetDateTime.now());
                user = userRepository.save(user);
                log.info("User {} ({}) is successfully authenticated.", user.getUsername(), steamId);
            }

            // JWT generation
            String jwtToken = jwtService.generateToken(user.getId(), steamId);

            // Gateway
            ResolveSteamAuthResponse response = ResolveSteamAuthResponse.newBuilder()
                    .setUserId(user.getId().toString())
                    .setSteamId(steamId)
                    .setToken(jwtToken)
                    .setIsNewUser(isNewUser)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("Auth error: {}", e.getMessage(), e);
            responseObserver.onError(Status.UNAUTHENTICATED
                    .withDescription("Auth error: " + e.getMessage())
                    .asRuntimeException());
        }
    }
}
