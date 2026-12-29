package ma.enset.securedocs.auth;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * V2 (V-24): refuse les mots de passe trop courants. La liste de blocage est publique
 * (ce n'est pas un secret) et chargee depuis common-passwords.txt.
 */
@Component
public class CommonPasswords {

    private final Set<String> blocked = new HashSet<>();

    public CommonPasswords() {
        try (InputStream in = getClass().getResourceAsStream("/common-passwords.txt");
                BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String value = line.trim();
                if (!value.isEmpty() && !value.startsWith("#")) {
                    blocked.add(value.toLowerCase(Locale.ROOT));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de charger la liste des mots de passe courants", e);
        }
    }

    public boolean isCommon(String password) {
        return password != null && blocked.contains(password.toLowerCase(Locale.ROOT));
    }
}
