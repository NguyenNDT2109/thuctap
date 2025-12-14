package com.shop.service;

import com.shop.model.Role;
import com.shop.model.User;
import com.shop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    public User registerUser(User userPlaintextPassword) {
        if (userRepository.existsByUsername(userPlaintextPassword.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        userPlaintextPassword.setPassword(passwordEncoder.encode(userPlaintextPassword.getPassword()));
        if (userPlaintextPassword.getRole() == null) userPlaintextPassword.setRole(Role.USER);
        return userRepository.save(userPlaintextPassword);
    }
}
