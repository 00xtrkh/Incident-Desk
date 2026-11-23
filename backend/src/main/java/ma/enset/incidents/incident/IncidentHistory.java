package ma.enset.incidents.incident;

import jakarta.persistence.*;
import ma.enset.incidents.account.User;
import java.time.Instant;

@Entity
public class IncidentHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    Incident incident;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    User author;
    @Column(nullable = false, length = 300)
    String event;
    @Column(nullable = false)
    Instant createdAt;

    protected IncidentHistory() {}
    IncidentHistory(Incident incident, User author, String event, Instant now) {
        this.incident = incident;
        this.author = author;
        this.event = event;
        createdAt = now;
    }
}
