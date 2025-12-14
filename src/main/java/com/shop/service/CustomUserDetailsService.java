package com.shop.service;

import com.shop.model.User;
import com.shop.repository.UserRepository;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> op = userRepo.findByUsername(username);
        if (op.isEmpty()) throw new UsernameNotFoundException("User not found");

        User u = op.get();

        String role = (u.getRole() == null) ? "ROLE_USER" : String.valueOf(u.getRole());
        if (!role.startsWith("ROLE_")) role = "ROLE_" + role;

        List<SimpleGrantedAuthority> auth =
                Collections.singletonList(new SimpleGrantedAuthority(role));

        return new org.springframework.security.core.userdetails.User(u.getUsername(), u.getPassword(), auth);
    }
}
