package com.example.tasktracker.week9.capstone.security;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SecurityAccountProvisioner implements ApplicationRunner {
    private final Environment environment;
    private final SecurityUserRepository users;
    private final PasswordEncoder encoder;

    public SecurityAccountProvisioner(Environment environment, SecurityUserRepository users, PasswordEncoder encoder) {
        this.environment = environment; this.users = users; this.encoder = encoder;
    }

    @Override @Transactional
    public void run(ApplicationArguments args) {
        provision("APP_READER_USERNAME", "APP_READER_PASSWORD", "READER");
        provision("APP_MANAGER_USERNAME", "APP_MANAGER_PASSWORD", "MANAGER");
    }

    private void provision(String usernameKey, String passwordKey, String role) {
        String username = environment.getProperty(usernameKey);
        String password = environment.getProperty(passwordKey);
        if ((username == null || username.isBlank()) && (password == null || password.isBlank())) return;
        if (username == null || username.isBlank() || password == null || password.length() < 12)
            throw new IllegalStateException(usernameKey + " and " + passwordKey + " must be set together; password must be at least 12 characters.");
        if (users.findByUsername(username).isEmpty())
            users.save(new SecurityUser(username, encoder.encode(password), role));
    }
}