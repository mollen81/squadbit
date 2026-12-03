package com.squad.user.service;

import com.squad.user.grpc.*;
import com.squad.user.client.SteamWebApiClient;
import com.squad.user.domain.entity.User;
import com.squad.user.kafka.event.UserRegisteredEvent;
import com.squad.user.kafka.KafkaProducer;
import com.squad.user.repository.UserRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.OffsetDateTime;
import java.util.Optional;

@GrpcService
@Slf4j
@RequiredArgsConstructor
public class UserGrpcService extends UserServiceGrpc.UserServiceImplBase {

    private final SteamOpenIdValidator steamOpenIdValidator;
    private final SteamWebApiClient steamWebApiClient;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final KafkaProducer kafkaProducer;
    private final UserService userService;
    private final AuthService authService;


    @Override
    public void signUp(SignUpRequest request, StreamObserver<SignUpResponse> streamObserver) {
        try {
            SignUpResponse response = authService.signUp(request.getEmail(), request.getPassword(), request.getUsername());

            streamObserver.onNext(response);
            streamObserver.onCompleted();
        }
        catch (IllegalStateException e) {
            log.error("Sign up error: {}", e.getMessage(), e);
            streamObserver.onError(Status.UNAUTHENTICATED
                    .withDescription("Sign up error: " + e.getMessage())
                    .asRuntimeException());
        }
    }

    public void signIn(SignInRequest request, StreamObserver<SignInResponse> streamObserver) {
        try {
            SignInResponse response = authService.signIn(request.getEmail(), request.getPassword());

            streamObserver.onNext(response);
            streamObserver.onCompleted();
        }
        catch (IllegalStateException e) {
            log.error("Sign in error: {}", e.getMessage(), e);
            streamObserver.onError(Status.UNAUTHENTICATED
                    .withDescription("Sign in error: " + e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void resolveSteamAuth(com.squad.user.grpc.ResolveSteamAuthRequest request, StreamObserver<ResolveSteamAuthResponse> streamObserver) {
        try {
            authService.resolveSteamAuth(request, streamObserver);
        }
        catch (Exception e) {
            log.error("Auth error: {}", e.getMessage(), e);
            streamObserver.onError(Status.UNAUTHENTICATED
                    .withDescription("Auth error: " + e.getMessage())
                    .asRuntimeException());
        }
    }
}