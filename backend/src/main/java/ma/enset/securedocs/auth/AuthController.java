package ma.enset.securedocs.auth;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import ma.enset.securedocs.user.Role;
import ma.enset.securedocs.user.User;
import ma.enset.securedocs.user.UserRepository;
import ma.enset.securedocs.user.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@SecurityRequirements
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;
    private final TokenDenylist denylist;
    private final LoginRateLimiter rateLimiter;
    private final CommonPasswords commonPasswords;

    public AuthController(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            TokenService tokens,
            TokenDenylist denylist,
            LoginRateLimiter rateLimiter,
            CommonPasswords commonPasswords) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
        this.denylist = denylist;
        this.rateLimiter = rateLimiter;
        this.commonPasswords = commonPasswords;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        String email = normalize(request.email());
        // V2 (V-24): reject passwords that are too common (same answer whether the account exists or not).
        if (commonPasswords.isCommon(request.password())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password too common");
        }
        // V2 (V-09): always hash, so the response time does not reveal whether the account exists.
        String hash = passwordEncoder.encode(request.password());
        if (!users.existsByEmail(email)) {
            // The role is never read from the request: every new account is a USER
            users.save(new User(email, hash, Role.USER));
        }
        // Same body whether the account was just created or already existed.
        return new RegisterResponse(email);
    }

    // V2 (V-07): failed attempts are limited per account; past the threshold the API answers 429.
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        String email = normalize(request.email());
        if (rateLimiter.isBlocked(email)) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS, "Too many attempts, try again later");
        }
        Optional<User> found = users.findByEmail(email)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()));
        if (found.isEmpty()) {
            rateLimiter.recordFailure(email);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        rateLimiter.reset(email);
        User user = found.get();
        return new LoginResponse(tokens.createToken(user), UserResponse.from(user));
    }

    // V2 (V-06): la deconnexion revoque le jeton courant, qui ne marche plus ensuite.
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal Jwt jwt) {
        if (jwt != null) {
            denylist.deny(jwt.getId(), jwt.getExpiresAt());
        }
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
