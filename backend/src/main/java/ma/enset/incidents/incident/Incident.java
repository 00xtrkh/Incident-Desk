package ma.enset.incidents.incident;

import jakarta.persistence.*;
import ma.enset.incidents.account.User;
import java.time.Instant;

@Entity
@Table(indexes = {@Index(columnList = "creator_id"), @Index(columnList = "technician_id")})
public class Incident {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false, length = 150)
    String title;
    @Column(nullable = false, length = 4000)
    String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    Category category;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    Priority priority;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    Status status = Status.OPEN;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "creator_id")
    User createdBy;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "technician_id")
    User assignedTo;
    @Column(nullable = false, updatable = false)
    Instant createdAt;
    @Column(nullable = false)
    Instant updatedAt;

    protected Incident() {}
    Incident(IncidentData.Create input, User creator, Instant now) {
        title = input.title().strip();
        description = input.description().strip();
        category = input.category();
        priority = input.priority();
        createdBy = creator;
        createdAt = updatedAt = now;
    }
}
