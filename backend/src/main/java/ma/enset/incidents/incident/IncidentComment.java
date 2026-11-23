package ma.enset.incidents.incident;

import jakarta.persistence.*;
import ma.enset.incidents.account.User;
import java.time.Instant;

@Entity
public class IncidentComment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    Incident incident;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    User author;
    @Column(nullable = false, length = 2000)
    String body;
    @Column(nullable = false)
    Instant createdAt;

    protected IncidentComment() {}
    IncidentComment(Incident incident, User author, String body, Instant now) {
        this.incident = incident;
        this.author = author;
        this.body = body;
        createdAt = now;
    }
}
