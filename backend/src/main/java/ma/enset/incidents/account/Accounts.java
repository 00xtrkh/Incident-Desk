package ma.enset.incidents.account;

import ma.enset.incidents.common.ApiException;
import ma.enset.incidents.security.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import static org.springframework.http.HttpStatus.*;
import static ma.enset.incidents.account.AccountData.*;

@Service
@Transactional
public class Accounts {
    private final UserRepository users;
    private final BCryptPasswordEncoder passwords;
    private final Tokens tokens;
    public Accounts(UserRepository users, BCryptPasswordEncoder passwords, Tokens tokens) {
        this.users = users;
        this.passwords = passwords;
        this.tokens = tokens;
    }

    public View register(Register input) {
        String email = normalize(input.email());
        if (users.existsByEmail(email)) throw new ApiException(CONFLICT, "Adresse e-mail déjà utilisée");
        User user = new User(input.fullName().strip(), email, hash(input.password()), Role.EMPLOYEE);
        return View.of(users.saveAndFlush(user));
    }

    @Transactional(readOnly = true)
    public Session login(Login input) {
        User user = users.findByEmail(normalize(input.email())).orElse(null);
        if (user == null || !user.isEnabled() || !matches(input.password(), user)) {
            throw new ApiException(UNAUTHORIZED, "Identifiants incorrects ou compte désactivé");
        }
        return session(user);
    }

    public Session update(long id, Profile input) {
        User user = lock(id);
        String email = normalize(input.email());
        if (!user.getEmail().equals(email) && users.existsByEmail(email))
            throw new ApiException(CONFLICT, "Adresse e-mail déjà utilisée");
        user.updateProfile(input.fullName().strip(), email);
        users.flush();
        return session(user);
    }

    public void password(long id, Password input) {
        User user = lock(id);
        if (!matches(input.oldPassword(), user)) throw new ApiException(BAD_REQUEST, "Ancien mot de passe incorrect");
        if (!input.newPassword().equals(input.confirmation())) throw new ApiException(BAD_REQUEST, "La confirmation diffère");
        user.changePassword(hash(input.newPassword()));
    }

    public View enable(long id, boolean enabled, Actor actor) {
        if (id == actor.id() && !enabled) throw new ApiException(CONFLICT, "Votre propre compte doit rester actif");
        User user = lock(id);
        user.setEnabled(enabled);
        return View.of(user);
    }

    private User lock(long id) {
        return users.lockById(id).orElseThrow(() -> new ApiException(NOT_FOUND, "Utilisateur introuvable"));
    }

    public User get(long id) {
        return users.findById(id).orElseThrow(() -> new ApiException(NOT_FOUND, "Utilisateur introuvable"));
    }

    private Session session(User user) {
        return new Session(tokens.issue(user), user.getRole(), user.getFullName(), user.getEmail());
    }
    private static String normalize(String email) { return email.strip().toLowerCase(Locale.ROOT); }

    private boolean matches(String raw, User user) {
        return raw.getBytes(StandardCharsets.UTF_8).length <= 72 && passwords.matches(raw, user.passwordHash());
    }
    private String hash(String raw) {
        if (raw.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new ApiException(BAD_REQUEST, "Le mot de passe dépasse 72 octets");
        return passwords.encode(raw);
    }
}
