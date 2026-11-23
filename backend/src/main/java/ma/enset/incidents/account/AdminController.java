package ma.enset.incidents.account;

import ma.enset.incidents.incident.*;
import ma.enset.incidents.security.Actor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static ma.enset.incidents.account.AccountData.View;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final Accounts accounts;
    private final UserRepository users;
    private final IncidentRepository incidents;
    public AdminController(Accounts accounts, UserRepository users, IncidentRepository incidents) {
        this.accounts = accounts;
        this.users = users;
        this.incidents = incidents;
    }

    @GetMapping("/users")
    public List<View> users() { return users.findAllByOrderByFullNameAsc().stream().map(View::of).toList(); }

    @PutMapping("/users/{id}/enable")
    public View enable(@AuthenticationPrincipal Actor actor, @PathVariable long id) {
        return accounts.enable(id, true, actor);
    }

    @PutMapping("/users/{id}/disable")
    public View disable(@AuthenticationPrincipal Actor actor, @PathVariable long id) {
        return accounts.enable(id, false, actor);
    }

    public record Statistics(long users, long employees, long technicians, long incidents,
                             long open, long inProgress, long closed) {}
    @GetMapping("/statistics")
    public Statistics statistics() {
        return new Statistics(users.count(), users.countByRole(Role.EMPLOYEE), users.countByRole(Role.TECHNICIAN),
                incidents.count(), incidents.countByStatus(Status.OPEN), incidents.countByStatus(Status.IN_PROGRESS),
                incidents.countByStatus(Status.CLOSED));
    }
}
