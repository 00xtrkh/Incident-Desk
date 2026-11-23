package ma.enset.incidents.account;

import jakarta.validation.Valid;
import ma.enset.incidents.security.Actor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import static ma.enset.incidents.account.AccountData.*;

@RestController
public class AccountController {
    private final Accounts accounts;
    public AccountController(Accounts accounts) { this.accounts = accounts; }

    @PostMapping("/auth/register") @ResponseStatus(HttpStatus.CREATED)
    public View register(@Valid @RequestBody Register body) { return accounts.register(body); }

    @PostMapping("/auth/login")
    public Session login(@Valid @RequestBody Login body) { return accounts.login(body); }

    @GetMapping("/api/profile")
    public View profile(@AuthenticationPrincipal Actor actor) { return View.of(accounts.get(actor.id())); }

    @PutMapping("/api/profile")
    public Session update(@AuthenticationPrincipal Actor actor, @Valid @RequestBody Profile body) {
        return accounts.update(actor.id(), body);
    }

    @PutMapping("/api/profile/password") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void password(@AuthenticationPrincipal Actor actor, @Valid @RequestBody Password body) {
        accounts.password(actor.id(), body);
    }
}
