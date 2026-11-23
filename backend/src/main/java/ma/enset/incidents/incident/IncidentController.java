package ma.enset.incidents.incident;

import jakarta.validation.Valid;
import ma.enset.incidents.security.Actor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static ma.enset.incidents.incident.IncidentData.*;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {
    private final IncidentService service;
    public IncidentController(IncidentService service) { this.service = service; }

    @PostMapping @PreAuthorize("hasRole('EMPLOYEE')") @ResponseStatus(HttpStatus.CREATED)
    public Summary create(@AuthenticationPrincipal Actor actor, @Valid @RequestBody Create body) {
        return service.create(actor, body);
    }

    @GetMapping("/my") @PreAuthorize("hasRole('EMPLOYEE')")
    public List<Summary> mine(@AuthenticationPrincipal Actor actor) { return service.list(actor); }

    @GetMapping("/assigned") @PreAuthorize("hasRole('TECHNICIAN')")
    public List<Summary> assigned(@AuthenticationPrincipal Actor actor) { return service.list(actor); }

    @GetMapping @PreAuthorize("hasRole('ADMIN')")
    public List<Summary> all(@AuthenticationPrincipal Actor actor) { return service.list(actor); }

    @GetMapping("/{id}")
    public Detail detail(@AuthenticationPrincipal Actor actor, @PathVariable long id) { return service.detail(actor, id); }

    @PutMapping("/{id}/assign/{technicianId}") @PreAuthorize("hasRole('ADMIN')")
    public Summary assign(@AuthenticationPrincipal Actor actor, @PathVariable long id, @PathVariable long technicianId) {
        return service.assign(actor, id, technicianId);
    }

    @PutMapping("/{id}/status") @PreAuthorize("hasAnyRole('TECHNICIAN','ADMIN')")
    public Summary status(@AuthenticationPrincipal Actor actor, @PathVariable long id, @Valid @RequestBody Change body) {
        return service.change(actor, id, body.status());
    }

    @PostMapping("/{id}/comments") @PreAuthorize("hasRole('TECHNICIAN')") @ResponseStatus(HttpStatus.CREATED)
    public Entry comment(@AuthenticationPrincipal Actor actor, @PathVariable long id, @Valid @RequestBody Note body) {
        return service.comment(actor, id, body.body());
    }
}
