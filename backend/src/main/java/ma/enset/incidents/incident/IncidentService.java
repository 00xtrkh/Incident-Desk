package ma.enset.incidents.incident;

import ma.enset.incidents.account.*;
import ma.enset.incidents.common.ApiException;
import ma.enset.incidents.security.Actor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.List;
import static ma.enset.incidents.incident.IncidentData.*;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true)
public class IncidentService {
    private final IncidentRepository incidents;
    private final HistoryRepository history;
    private final CommentRepository comments;
    private final Accounts accounts;
    private final Clock clock;

    public IncidentService(IncidentRepository incidents, HistoryRepository history,
                           CommentRepository comments, Accounts accounts, Clock clock) {
        this.incidents = incidents;
        this.history = history;
        this.comments = comments;
        this.accounts = accounts;
        this.clock = clock;
    }

    @Transactional
    public Summary create(Actor actor, Create body) {
        User creator = accounts.get(actor.id());
        Incident incident = incidents.save(new Incident(body, creator, clock.instant()));
        record(incident, creator, "Incident déclaré");
        return Summary.of(incident);
    }

    public List<Summary> list(Actor actor) {
        List<Incident> rows = switch (actor.role()) {
            case EMPLOYEE -> incidents.findByCreatedByIdOrderByCreatedAtDescIdDesc(actor.id());
            case TECHNICIAN -> incidents.findByAssignedToIdOrderByCreatedAtDescIdDesc(actor.id());
            case ADMIN -> incidents.findAllByOrderByCreatedAtDescIdDesc();
        };
        return rows.stream().map(Summary::of).toList();
    }

    public Detail detail(Actor actor, long id) {
        Incident i = incidents.findById(id).orElseThrow(this::missing);
        checkAccess(i, actor);
        var events = history.findByIncidentIdOrderByCreatedAtAscIdAsc(id).stream()
                .map(h -> new Entry(h.id, h.createdAt, Person.of(h.author), h.event)).toList();
        var notes = comments.findByIncidentIdOrderByCreatedAtAscIdAsc(id).stream()
                .map(c -> new Entry(c.id, c.createdAt, Person.of(c.author), c.body)).toList();
        return new Detail(Summary.of(i), i.description, events, notes);
    }

    @Transactional
    public Summary assign(Actor actor, long id, long technicianId) {
        Incident i = incidents.lockById(id).orElseThrow(this::missing);
        editable(i);
        User tech = accounts.get(technicianId);
        if (tech.getRole() != Role.TECHNICIAN || !tech.isEnabled())
            throw new ApiException(BAD_REQUEST, "Choisissez un technicien actif");
        if (i.assignedTo == null || !i.assignedTo.getId().equals(technicianId)) {
            i.assignedTo = tech;
            record(i, accounts.get(actor.id()), "Affecté à " + tech.getFullName());
        }
        return Summary.of(i);
    }

    @Transactional
    public Summary change(Actor actor, long id, Status target) {
        Incident i = incidents.lockById(id).orElseThrow(this::missing);
        checkAccess(i, actor);
        editable(i);
        if (target == i.status) return Summary.of(i);
        boolean allowed = switch (i.status) {
            case OPEN -> i.assignedTo != null && (target == Status.ASSIGNED || target == Status.IN_PROGRESS);
            case ASSIGNED -> target == Status.IN_PROGRESS;
            case IN_PROGRESS -> target == Status.RESOLVED;
            case RESOLVED -> target == Status.CLOSED;
            case CLOSED -> false;
        };
        if (!allowed) throw new ApiException(CONFLICT, "Transition non autorisée");
        Status previous = i.status;
        i.status = target;
        record(i, accounts.get(actor.id()), previous + " → " + target);
        return Summary.of(i);
    }

    @Transactional
    public Entry comment(Actor actor, long id, String body) {
        Incident i = incidents.lockById(id).orElseThrow(this::missing);
        checkAccess(i, actor);
        editable(i);
        User author = accounts.get(actor.id());
        i.updatedAt = clock.instant();
        var note = comments.save(new IncidentComment(i, author, body.strip(), i.updatedAt));
        return new Entry(note.id, note.createdAt, Person.of(author), note.body);
    }

    private void checkAccess(Incident i, Actor actor) {
        boolean permitted = switch (actor.role()) {
            case ADMIN -> true;
            case EMPLOYEE -> i.createdBy.getId().equals(actor.id());
            case TECHNICIAN -> i.assignedTo != null && i.assignedTo.getId().equals(actor.id());
        };
        if (!permitted) throw new ApiException(FORBIDDEN, "Accès interdit à cet incident");
    }

    private void record(Incident i, User author, String message) {
        i.updatedAt = clock.instant();
        history.save(new IncidentHistory(i, author, message, i.updatedAt));
    }
    private void editable(Incident i) {
        if (i.status == Status.CLOSED) throw new ApiException(CONFLICT, "Cet incident est clôturé");
    }
    private ApiException missing() { return new ApiException(NOT_FOUND, "Incident introuvable"); }
}
