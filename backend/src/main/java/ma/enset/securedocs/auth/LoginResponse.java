package ma.enset.securedocs.auth;

import ma.enset.securedocs.user.UserResponse;

public record LoginResponse(String token, UserResponse user) {
}
