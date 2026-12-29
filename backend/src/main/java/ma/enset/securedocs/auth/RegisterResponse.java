package ma.enset.securedocs.auth;

/**
 * V2 (V-09): reponse d'inscription volontairement pauvre. Elle est identique que le
 * compte existe deja ou non, pour ne pas reveler quels e-mails ont un compte.
 */
public record RegisterResponse(String email) {
}
