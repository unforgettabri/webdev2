package com.example.tasktracker.week9.capstone.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.*;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository contextRepository;
    public AuthApiController(AuthenticationManager authenticationManager, SecurityContextRepository contextRepository) {
        this.authenticationManager = authenticationManager; this.contextRepository = contextRepository;
    }

    @GetMapping("/csrf")
    public CsrfInfo csrf(CsrfToken token) { return new CsrfInfo(token.getHeaderName(), token.getToken()); }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            contextRepository.saveContext(context, servletRequest, servletResponse);
            return ResponseEntity.ok(UserInfo.from(authentication));
        } catch (AuthenticationException ex) {
            SecurityContextHolder.clearContext();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthError(401, "Invalid username or password."));
        }
    }

    @GetMapping("/me")
    public UserInfo me(Authentication authentication) { return UserInfo.from(authentication); }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record CsrfInfo(String headerName, String token) {}
    public record AuthError(int status, String message) {}
    public record UserInfo(String username, List<String> roles) {
        static UserInfo from(Authentication authentication) {
            return new UserInfo(authentication.getName(), authentication.getAuthorities().stream()
                .map(a -> a.getAuthority()).toList());
        }
    }
}