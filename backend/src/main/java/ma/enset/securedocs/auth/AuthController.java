package ma.enset.securedocs.auth;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import java.util.Locale;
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

    public AuthController(
            UserRepository users, PasswordEncoder passwordEncoder, TokenService tokens, TokenDenylist denylist) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
        this.denylist = denylist;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        // The role is never read from the request: every new account is a USER
        User user = new User(email, passwordEncoder.encode(request.password()), Role.USER);
        return UserResponse.from(users.save(user));
    }

    // VULN-06 (v1): no limit on failed attempts, passwords can be brute-forced
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        User user = users.findByEmail(normalize(request.email()))
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password"));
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
