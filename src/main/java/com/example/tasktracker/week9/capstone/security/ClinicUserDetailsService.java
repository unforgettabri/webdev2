package com.example.tasktracker.week9.capstone.security;

import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class ClinicUserDetailsService implements UserDetailsService {
    private final SecurityUserRepository users;
    public ClinicUserDetailsService(SecurityUserRepository users) { this.users = users; }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SecurityUser user = users.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Invalid username or password"));
        return User.withUsername(user.getUsername()).password(user.getPasswordHash())
            .authorities("ROLE_" + user.getRole()).disabled(!user.isEnabled()).build();
    }
}