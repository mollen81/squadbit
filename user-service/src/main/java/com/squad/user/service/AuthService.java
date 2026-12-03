package com.squad.user.service;

import com.squad.user.client.SteamWebApiClient;
import com.squad.user.domain.entity.User;
import com.squad.user.grpc.ResolveSteamAuthResponse;
import com.squad.user.grpc.SignInResponse;
import com.squad.user.grpc.SignUpResponse;
import com.squad.user.kafka.KafkaProducer;
import com.squad.user.kafka.event.UserEmailConfirmationEvent;
import com.squad.user.kafka.event.UserRegisteredEvent;
import com.squad.user.repository.UserRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final KafkaProducer kafkaProducer;
    private final JwtService jwtService;


    @Transactional
    public SignUpResponse signUp(String email, String rawPassword, String username) {
        if(userService.getUserByEmail(email) != null) {
            throw new IllegalStateException("User with email " + email + " already exists");
        }

        String encodedPassword = passwordEncoder.encode(rawPassword);

        User user = new User();
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setUsername(username);

        userRepository.save(user);

        UserEmailConfirmationEvent kafkaEvent = new UserEmailConfirmationEvent(email, user.getId());
        kafkaProducer.sendUserMailConfirmationEvent(kafkaEvent);

        return SignUpResponse.newBuilder().build();
    }


    @Transactional
    public SignInResponse signIn(String email, String rawPassword) {
        if(email.isEmpty()) {
            throw new IllegalStateException("Email cannot be empty");
        }
        if(rawPassword.isEmpty()) {
            throw new IllegalStateException("Password cannot be empty");
        }

        String message;

        String encodedPassword = passwordEncoder.encode(rawPassword);

        User user = userService.getUserByEmail(email);

        if(user == null) {
            message = "User with email " + email + " not exists. Check it or register.";
        }

        if(!encodedPassword.matches(user.getPassword())) {
            message = "Password incorrect. Try again.";
        }

        message = "Authentication done successfully";

        return SignInResponse.newBuilder().setMessage(message).build();
    }


    @Transactional
    public void resolveSteamAuth(com.squad.user.grpc.ResolveSteamAuthRequest request, StreamObserver<ResolveSteamAuthResponse> responseObserver) {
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
            kafkaProducer.sendUserRegisteredEvent(event);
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
    }
}
