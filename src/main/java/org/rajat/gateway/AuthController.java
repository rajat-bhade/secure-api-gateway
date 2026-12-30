package org.rajat.gateway;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    public record Credentials(@NotBlank @Size(min = 3, max = 30) String username,
                              @NotBlank @Size(min = 8, max = 64) String password) { }

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager auth;
    private final JwtService jwt;

    public AuthController(UserRepository repo, PasswordEncoder encoder, AuthenticationManager auth, JwtService jwt) {
        this.repo = repo;
        this.encoder = encoder;
        this.auth = auth;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody Credentials c) {
        if (repo.existsByUsername(c.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        }
        // Role is fixed here so nobody can register as ADMIN
        repo.save(new User(c.username(), encoder.encode(c.password()), User.Role.USER));
        return Map.of("message", "Registered");
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody Credentials c) {
        auth.authenticate(new UsernamePasswordAuthenticationToken(c.username(), c.password()));
        return Map.of("token", jwt.createToken(c.username()));
    }
}
