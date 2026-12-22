package com.squad.user.service;

import com.google.protobuf.Timestamp;
import com.squad.user.grpc.*;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.UUID;

@GrpcService
@Slf4j
@RequiredArgsConstructor
public class UserGrpcService extends UserServiceGrpc.UserServiceImplBase {

    private final UserService userService;

    @Override
    public void getUserById(GetUserByIdRequest request, StreamObserver<GetUserByIdResponse> streamObserver) {
        try {
            var serviceResponse = userService.getUserDtoById(UUID.fromString(request.getId()));
            User userDto = User.newBuilder()
                    .setId(serviceResponse.id().toString())
                    .setUsername(serviceResponse.username())
                    .setAvatarUrl(serviceResponse.avatarUrl())
                    .setSteamId(serviceResponse.steamId())
                    .setCreatedAt(Timestamp.newBuilder()
                            .setSeconds(serviceResponse.createdAt().getSecond())
                            .setNanos(serviceResponse.createdAt().getNano())
                            .build()
                    )
                    .setLastLoginAt(Timestamp.newBuilder()
                            .setSeconds(serviceResponse.createdAt().getSecond())
                            .setNanos(serviceResponse.createdAt().getNano())
                            .build())
                    .build();

            streamObserver.onNext(GetUserByIdResponse.newBuilder().setUser(userDto).build());
            streamObserver.onCompleted();
        }
        catch (IllegalArgumentException e) {
            log.error("Get user by id error: {}", e.getMessage(), e);
            streamObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Get user by id error: " + e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void getUserByUsername(GetUserByUsernameRequest request, StreamObserver<GetUSerByUsernameResponse> streamObserver) {
        try {
            var serviceResponse = userService.getUserDtoByUsername(request.getUsername());
            User userDto = User.newBuilder()
                    .setId(serviceResponse.id().toString())
                    .setUsername(serviceResponse.username())
                    .setAvatarUrl(serviceResponse.avatarUrl())
                    .setSteamId(serviceResponse.steamId())
                    .setCreatedAt(Timestamp.newBuilder()
                            .setSeconds(serviceResponse.createdAt().getSecond())
                            .setNanos(serviceResponse.createdAt().getNano())
                            .build()
                    )
                    .setLastLoginAt(Timestamp.newBuilder()
                            .setSeconds(serviceResponse.createdAt().getSecond())
                            .setNanos(serviceResponse.createdAt().getNano())
                            .build())
                    .build();

            streamObserver.onNext(GetUSerByUsernameResponse.newBuilder().setUser(userDto).build());
            streamObserver.onCompleted();
        }
        catch (IllegalArgumentException e) {
            log.error("Get user by username error: {}", e.getMessage(), e);
            streamObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Get user by username error: " + e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void getUserBySteamId(GetUserBySteamIdRequest request, StreamObserver<GetUserBySteamIdResponse> streamObserver) {
        try {
            var serviceResponse = userService.getUserDtoBySteamId(request.getSteamId());
            User userDto = User.newBuilder()
                    .setId(serviceResponse.id().toString())
                    .setUsername(serviceResponse.username())
                    .setAvatarUrl(serviceResponse.avatarUrl())
                    .setSteamId(serviceResponse.steamId())
                    .setCreatedAt(Timestamp.newBuilder()
                            .setSeconds(serviceResponse.createdAt().getSecond())
                            .setNanos(serviceResponse.createdAt().getNano())
                            .build()
                    )
                    .setLastLoginAt(Timestamp.newBuilder()
                            .setSeconds(serviceResponse.createdAt().getSecond())
                            .setNanos(serviceResponse.createdAt().getNano())
                            .build())
                    .build();

            streamObserver.onNext(GetUserBySteamIdResponse.newBuilder().setUser(userDto).build());
            streamObserver.onCompleted();
        }
        catch (IllegalArgumentException e) {
            log.error("Get user by SteamId error: {}", e.getMessage(), e);
            streamObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Get user by SteamId error: " + e.getMessage())
                    .asRuntimeException());
        }
    }
}