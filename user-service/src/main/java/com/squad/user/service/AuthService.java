package com.squad.user.service;

import com.squad.user.domain.entity.User;
import com.squad.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final UserService userService;

    public void registerUser(String email, String rawPassword) {
        String encodedPassword = passwordEncoder.encode(rawPassword);

        User user = new User();
        user.setEmail(email);
        user.setPassword(encodedPassword);

        userRepository.save(user);
    }

    public boolean authUser(String email, String rawPassword) {
        String encodedPassword = passwordEncoder.encode(rawPassword);

        User user = userService.getUserByEmail(email);

        return encodedPassword.matches(user.getPassword());
    }
}
