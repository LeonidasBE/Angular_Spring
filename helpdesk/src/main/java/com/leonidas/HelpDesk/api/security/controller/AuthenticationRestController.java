package com.leonidas.HelpDesk.api.security.controller;

import com.leonidas.HelpDesk.api.dto.UserResponse;
import com.leonidas.HelpDesk.api.entity.User;
import com.leonidas.HelpDesk.api.security.jwt.JwtAuthenticationRequest;
import com.leonidas.HelpDesk.api.security.jwt.JwtTokenUtil;
import com.leonidas.HelpDesk.api.security.model.CurrentUser;
import com.leonidas.HelpDesk.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class AuthenticationRestController {
    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil tokens;
    private final UserService users;

    @GetMapping("/api/csrf")
    public ResponseEntity<Void> csrf(CsrfToken token) {
        // Materialize the deferred token in the XSRF-TOKEN cookie without reflecting it in the body.
        token.getToken();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/auth")
    public ResponseEntity<CurrentUser> createAuthenticationToken(@RequestBody JwtAuthenticationRequest request) {
        if (!StringUtils.hasText(request.getEmail()) || !StringUtils.hasText(request.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.getEmail(), request.getPassword()));
        return issueToken((UserDetails) authentication.getPrincipal());
    }

    @PostMapping("/api/refresh")
    public ResponseEntity<CurrentUser> refreshAndGetAuthenticationToken(@AuthenticationPrincipal UserDetails principal) {
        return issueToken(principal);
    }

    private ResponseEntity<CurrentUser> issueToken(UserDetails principal) {
        User user = users.findByEmail(principal.getUsername());
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(new CurrentUser(tokens.generateToken(principal), UserResponse.from(user)));
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public void unauthorized() {
    }
}
