package com.squadbit.auth.service;

import com.squadbit.auth.domain.entity.AuthAccount;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.squadbit.auth.repo.AuthAccountsRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {
    private AuthAccountsRepository accountsRepository;

    public AuthAccount createAccount(AuthAccount account) {
        return accountsRepository.save(account);
    }

    public AuthAccount getAccountById(UUID id) {
        return accountsRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Account with id: %s has not found".formatted(id.toString())));
    }

    public AuthAccount getAccountByEmail(String email) {
        return accountsRepository.findByEmail(email).orElseThrow(
                () -> new IllegalArgumentException("Account with email: %s has not found".formatted(email)));
    }

    public AuthAccount getAccountByUsername(String username) {
        return accountsRepository.findByEmail(username).orElseThrow(
                () -> new IllegalArgumentException("Account with username: %s has not found".formatted(username)));
    }

    public AuthAccount getAccountBySteamId(String steamId) {
        return accountsRepository.findBySteamId(steamId).orElseThrow(
                () -> new IllegalArgumentException("Account with SteamId: %s has not found".formatted(steamId)));
    }
}
