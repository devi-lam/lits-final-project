package com.tradingapp.auth;

import com.tradingapp.auth.dto.*;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;

@ApplicationScoped
public class AuthService {
    @Inject UserRepository users;

    @Transactional
    public UserResponse register(RegisterRequest req) {
        String email = req.email().toLowerCase(Locale.ROOT);
        if (users.findByEmail(email).isPresent()) {
            throw error(409, "Email already registered");
        }
        User u = new User();
        u.email = email;
        u.fullName = req.fullName();
        u.passwordHash = BcryptUtil.bcryptHash(req.password());
        users.persist(u);
        return UserResponse.from(u);
    }

    public LoginResponse login(LoginRequest req) {
        User u = users.findByEmail(req.email().toLowerCase(Locale.ROOT))
                .filter(x -> BcryptUtil.matches(req.password(), x.passwordHash))
                .orElseThrow(() -> error(401, "Invalid credentials"));
        String token = Jwt.upn(u.email).subject(u.id.toString())
                .groups("USER").expiresIn(Duration.ofHours(1)).sign();
        return new LoginResponse(token, UserResponse.from(u));
    }

    private WebApplicationException error(int status, String message) {
        return new WebApplicationException(Response.status(status)
                .entity(Map.of("message", message)).build());
    }
}